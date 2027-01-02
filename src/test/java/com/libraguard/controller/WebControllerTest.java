package com.libraguard.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Test: Girişsiz kullanıcının korumalı web sayfalarından /login'e yönlendirildiğini test eder.
    @Test
    void unauthenticatedRequestsRedirectToLogin() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    // Test: Hatalı girişte hata mesajıyla tekrar /login sayfasına dönüldüğünü test eder.
    @Test
    void invalidLoginRedirectsBackToLoginWithError() throws Exception {
        mockMvc.perform(formLogin("/login").user("wrong").password("wrong"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    // Test: Giriş yapmış ADMIN'in tüm ana web sayfalarını hatasız açabildiğini test eder.
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void authenticatedAdminCanRenderMainPages() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Libra")));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ana Sayfa")));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yeni Kitap Ekle")));

        mockMvc.perform(get("/members"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yeni Üye Ekle")));

        mockMvc.perform(get("/loans"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kitap Ödünç Ver")));
    }

    // Test: MEMBER'ın /members ve /loans sayfalarında 403 aldığını test eder.
    @Test
    @WithMockUser(username = "member", roles = "MEMBER")
    void memberGetsForbiddenOnMembersAndLoansWebPages() throws Exception {
        mockMvc.perform(get("/members"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/loans"))
                .andExpect(status().isForbidden());
    }
}
