package com.libraguard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.BookRequest;
import com.libraguard.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void cleanDatabase() {
        bookRepository.deleteAll();
    }

    // Test: Kitap oluşturma, listeleme, filtreleme, güncelleme ve silme (CRUD) akışını test eder.
    @Test
    void createListFilterUpdateAndDeleteBook() throws Exception {
        BookRequest first = new BookRequest(
                "Yazilim Kalite Notlari",
                "Zeynep Arslan",
                "978-111-222-333-4",
                "Yazilim",
                5,
                null
        );

        String createdJson = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn", is("9781112223334")))
                .andExpect(jsonPath("$.availableCopies", is(5)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(createdJson).get("id").asLong();

        mockMvc.perform(get("/api/books").param("query", "Kalite").param("category", "Yazilim"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(id.intValue())));

        BookRequest updated = new BookRequest(
                "Yazilim Kalite Notlari 2",
                "Zeynep Arslan",
                "9781112223334",
                "Yazilim",
                6,
                null
        );

        mockMvc.perform(put("/api/books/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Yazilim Kalite Notlari 2")))
                .andExpect(jsonPath("$.totalCopies", is(6)))
                .andExpect(jsonPath("$.availableCopies", is(6)));

        mockMvc.perform(delete("/api/books/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    // Test: Tekrarlı ISBN'de 409 Conflict, geçersiz veride 400 Bad Request döndüğünü test eder.
    @Test
    void returnsConflictOnDuplicateIsbnAndBadRequestOnInvalidPayload() throws Exception {
        BookRequest valid = new BookRequest("Ag Guvenligi", "Emre Celik", "1234567890", "Guvenlik", 2, 2);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        BookRequest invalidIsbn = new BookRequest("Hatali Kitap", "Emre Celik", "123", "Guvenlik", 1, 1);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidIsbn)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }

    // Test: Swagger/OpenAPI JSON dokümantasyon ucunun (/v3/api-docs) erişilebilir olduğunu test eder.
    @Test
    void openApiDocsEndpointIsAccessible() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title", is("LibraGuard API")));
    }
}
