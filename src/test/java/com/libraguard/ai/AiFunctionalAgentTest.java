package com.libraguard.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.MemberRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI Fonksiyonel Test Ajanı (ai_test_agent.py) tarafından doğrulanan
 * OpenAPI şeması, sınır değer ve negatif API senaryolarının JUnit 5 karşılığı.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AiFunctionalAgentTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Test: Swagger/OpenAPI şemasının temel uç noktaları (/api/books, members, loans) sunduğunu test eder.
    @Test
    @WithMockUser(roles = "ADMIN")
    void openApiDocsExposeCoreEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("/api/books")))
                .andExpect(content().string(containsString("/api/members")))
                .andExpect(content().string(containsString("/api/loans")));
    }

    // Test: Geçersiz ISBN ve 0 kopya gibi sınır/negatif kitap verilerinin 400 döndürdüğünü test eder.
    @Test
    @WithMockUser(roles = "ADMIN")
    void negativeAndBoundaryBookInputsReturn400() throws Exception {
        BookRequest invalidIsbn = new BookRequest("Test", "Yazar", "123", "Roman", 2, 2);
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidIsbn)))
                .andExpect(status().isBadRequest());

        BookRequest zeroCopies = new BookRequest("Test", "Yazar", "9781111111111", "Roman", 0, 0);
        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(zeroCopies)))
                .andExpect(status().isBadRequest());
    }

    // Test: Olmayan kayıtların 404, geçersiz üye e-postasının 400 döndürdüğünü test eder.
    @Test
    @WithMockUser(roles = "ADMIN")
    void nonExistentEntitiesAndInvalidMemberEmailReturnExpectedErrors() throws Exception {
        mockMvc.perform(get("/api/books/999999"))
                .andExpect(status().isNotFound());

        MemberRequest badEmail = new MemberRequest("Hatali Eposta", "not-an-email", true);
        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badEmail)))
                .andExpect(status().isBadRequest());

        BorrowRequest missingRefs = new BorrowRequest(999999L, 999999L, LocalDate.now());
        mockMvc.perform(post("/api/loans/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(missingRefs)))
                .andExpect(status().isNotFound());
    }
}
