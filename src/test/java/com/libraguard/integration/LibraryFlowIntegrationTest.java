package com.libraguard.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.ReturnRequest;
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

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class LibraryFlowIntegrationTest {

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
    void resetDatabase() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
    }

    private Long createBook(String title, String isbn, int copies) throws Exception {
        BookRequest req = new BookRequest(title, "Test Yazar", isbn, "Test", copies, copies);
        String body = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    private Long createMember(String name, String email) throws Exception {
        MemberRequest req = new MemberRequest(name, email, true);
        String body = mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    // Test: Gerçek DB'de 3 aktif kitap limitini ve ödünçteki kitabın silinemeyeceğini test eder.
    @Test
    void enforcesThreeActiveLoanLimitAndBlocksDeleteWhileBorrowed() throws Exception {
        Long memberId = createMember("Limit Uye", "limit@libraguard.test");
        Long b1 = createBook("Kitap 1", "9780000001001", 1);
        Long b2 = createBook("Kitap 2", "9780000001002", 1);
        Long b3 = createBook("Kitap 3", "9780000001003", 1);
        Long b4 = createBook("Kitap 4", "9780000001004", 1);

        LocalDate today = LocalDate.now();
        for (Long bookId : new Long[]{b1, b2, b3}) {
            mockMvc.perform(post("/api/loans/borrow")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new BorrowRequest(bookId, memberId, today))))
                    .andExpect(status().isCreated());
        }

        // 4. aktif kitap engellenmeli
        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowRequest(b4, memberId, today))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // Oduncteki kitap silinememeli
        mockMvc.perform(delete("/api/books/{id}", b1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    // Test: Gerçek DB'de gecikmiş üyenin yeni kitap alamadığını ve cezanın 150 TL'yi aşmadığını test eder.
    @Test
    void blocksBorrowWhenMemberHasOverdueBookAndCapsFineAt150Tl() throws Exception {
        Long memberId = createMember("Gecikmis Uye", "overdue@libraguard.test");
        Long b1 = createBook("Eski Odunc", "9780000002001", 1);
        Long b2 = createBook("Yeni Kitap", "9780000002002", 1);

        LocalDate oldBorrowDate = LocalDate.of(2026, 1, 1); // dueDate: 2026-01-15
        String loanJson = mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BorrowRequest(b1, memberId, oldBorrowDate))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        Long loanId = objectMapper.readTree(loanJson).get("id").asLong();

        // Son teslim tarihinden sonra yeni kitap alamaz
        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new BorrowRequest(b2, memberId, LocalDate.of(2026, 1, 20)))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        // 50 gun gecikme -> ust sinir 150 TL olmali
        mockMvc.perform(post("/api/loans/{id}/return", loanId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ReturnRequest(LocalDate.of(2026, 3, 6)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("RETURNED")))
                .andExpect(jsonPath("$.fineAmount", is(150)));
    }

    // Test: /actuator/health uç noktasının UP döndürdüğünü test eder.
    @Test
    void actuatorHealthReportsUp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("UP")));
    }
}
