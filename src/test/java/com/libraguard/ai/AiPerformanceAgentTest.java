package com.libraguard.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.BookRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI Performans & Eşzamanlılık Ajanı (ai_performance_agent.py) tarafından doğrulanan
 * yanıt süresi (SLA < 1000ms) ve tekrarlı ISBN çakışma kararlılığı (409 Conflict, 500 değil).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AiPerformanceAgentTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Test: Ardışık 15 kitap listeleme isteğinin yanıt süresi sınırı (SLA) içinde kaldığını test eder.
    @Test
    @WithMockUser(roles = "ADMIN")
    void burstBookListRequestsStayWithinLatencySla() throws Exception {
        long start = System.currentTimeMillis();
        for (int i = 0; i < 15; i++) {
            mockMvc.perform(get("/api/books")).andExpect(status().isOk());
        }
        long elapsedMs = System.currentTimeMillis() - start;
        assertTrue(elapsedMs < 5000, "15 ardışık GET /api/books isteği 5 saniyenin altında olmalı, gerçekleşen: " + elapsedMs + "ms");
    }

    // Test: Aynı ISBN tekrar gönderildiğinde sunucunun 500 yerine 409 Conflict döndürdüğünü test eder.
    @Test
    @WithMockUser(roles = "ADMIN")
    void duplicateIsbnReturns409ConflictInsteadOf500() throws Exception {
        String uniq = String.valueOf(System.nanoTime());
        String isbn = ("97877" + uniq.substring(Math.max(0, uniq.length() - 8)));
        BookRequest req = new BookRequest("Perf Test Kitap", "Yazar", isbn, "Yazılım", 2, 2);
        String json = objectMapper.writeValueAsString(req);

        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }
}
