package com.libraguard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.ReturnRequest;
import com.libraguard.model.Book;
import com.libraguard.model.Member;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class LoanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @BeforeEach
    @AfterEach
    void cleanDatabase() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
    }

    // Test: Ödünç verme ve iade alma API akışının stoğu güncelleyip ceza hesapladığını test eder.
    @Test
    void borrowAndReturnFlowUpdatesStockAndCalculatesFine() throws Exception {
        Book book = bookRepository.save(new Book("Clean Code", "Robert Martin", "9780132350884", "Yazilim", 1, 1));
        Member member = memberRepository.save(new Member("Melike Test", "melike.loan@example.com", true));

        LocalDate borrowDate = LocalDate.of(2026, 2, 1);
        BorrowRequest borrowRequest = new BorrowRequest(book.getId(), member.getId(), borrowDate);

        String loanJson = mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(borrowRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("ACTIVE")))
                .andExpect(jsonPath("$.dueDate", is("2026-02-15")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long loanId = objectMapper.readTree(loanJson).get("id").asLong();
        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isZero();

        mockMvc.perform(get("/api/loans").param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(post("/api/loans/{id}/return", loanId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReturnRequest(LocalDate.of(2026, 2, 18)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")))
                .andExpect(jsonPath("$.fineAmount", is(15)));

        assertThat(bookRepository.findById(book.getId()).orElseThrow().getAvailableCopies()).isEqualTo(1);

        // Ayni kayit ikinci kez iade edilemez
        mockMvc.perform(post("/api/loans/{id}/return", loanId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ReturnRequest(LocalDate.of(2026, 2, 19)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    // Test: Olmayan ödünçte 404, 0 stok veya pasif üyede 400 döndürdüğünü test eder.
    @Test
    void returnsNotFoundForMissingLoanAndBadRequestForZeroStockOrInactiveMember() throws Exception {
        mockMvc.perform(get("/api/loans/{id}", 99999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        Book outOfStock = bookRepository.save(new Book("Stoksuz Kitap", "Yazar", "9780000000999", "Roman", 1, 0));
        Member active = memberRepository.save(new Member("Aktif Uye", "aktif@example.com", true));
        Member passive = memberRepository.save(new Member("Pasif Uye", "pasif@example.com", false));
        Book inStock = bookRepository.save(new Book("Stoklu Kitap", "Yazar", "9780000000888", "Roman", 2, 2));

        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowRequest(outOfStock.getId(), active.getId(), LocalDate.now()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowRequest(inStock.getId(), passive.getId(), LocalDate.now()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }
}
