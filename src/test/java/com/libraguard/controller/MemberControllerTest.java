package com.libraguard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.MemberStatusRequest;
import com.libraguard.repository.MemberRepository;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(username = "admin", roles = "ADMIN")
class MemberControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @BeforeEach
    void cleanDatabase() {
        memberRepository.deleteAll();
    }

    // Test: Üye ekleme, listeleme, aktif/pasif yapma, güncelleme ve silme akışını test eder.
    @Test
    void createListToggleStatusUpdateAndDeleteMember() throws Exception {
        MemberRequest first = new MemberRequest("Ece Yildiz", "ECE.Yildiz@example.com", null);

        String createdJson = mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(first)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email", is("ece.yildiz@example.com")))
                .andExpect(jsonPath("$.active", is(true)))
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long id = objectMapper.readTree(createdJson).get("id").asLong();

        mockMvc.perform(get("/api/members").param("query", "Ece").param("active", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(id.intValue())));

        mockMvc.perform(patch("/api/members/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new MemberStatusRequest(false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active", is(false)));

        mockMvc.perform(get("/api/members").param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        MemberRequest updated = new MemberRequest("Ece Yildiz Sahin", "ece.sahin@example.com", true);

        mockMvc.perform(put("/api/members/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Ece Yildiz Sahin")))
                .andExpect(jsonPath("$.active", is(true)));

        mockMvc.perform(delete("/api/members/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/members/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    // Test: Tekrarlı e-postada 409 Conflict, geçersiz veride 400 Bad Request döndüğünü test eder.
    @Test
    void returnsConflictOnDuplicateEmailAndBadRequestOnInvalidPayload() throws Exception {
        MemberRequest valid = new MemberRequest("Kaan Oz", "kaan@example.com", true);

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(valid)))
                .andExpect(status().isCreated());

        MemberRequest duplicateDifferentCase = new MemberRequest("Kaan Oz 2", "KAAN@example.com", true);

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateDifferentCase)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));

        MemberRequest invalidEmail = new MemberRequest("", "gecersiz-eposta", true);

        mockMvc.perform(post("/api/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEmail)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }
}
