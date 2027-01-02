package com.libraguard.ai;

import com.libraguard.model.AppUser;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AI Güvenlik Test Ajanı (ai_security_agent.py) tarafından doğrulanan
 * kimliksiz erişim (401), yetki yükseltme engeli (403), SQL Injection ve veri sızıntısı kontrolleri.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AiSecurityAgentTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void ensureSecurityTestUsers() {
        if (!userRepository.existsByUsernameIgnoreCase("sec_admin")) {
            String hash = passwordEncoder.encode("libraguard");
            userRepository.save(new AppUser("sec_admin", "Sec Admin", "sec_admin@ai.local", hash, Role.ADMIN));
            userRepository.save(new AppUser("sec_member", "Sec Member", "sec_member@ai.local", hash, Role.MEMBER));
        }
    }

    // Test: Giriş yapılmadan /api/books isteğinin 401 Unauthorized ile reddedildiğini test eder.
    @Test
    void unauthenticatedApiRequestIsRejectedWith401() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized());
    }

    // Test: MEMBER rolünün /api/admin/users uç noktasına erişiminin 403 ile engellendiğini test eder.
    @Test
    void memberCannotEscalateToAdminUsersEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/users").with(httpBasic("sec_member", "libraguard")))
                .andExpect(status().isForbidden());
    }

    // Test: SQL Injection aramasının hata vermediğini ve yanıtta şifre hash'inin sızmadığını test eder.
    @Test
    void sqlInjectionQueryDoesNotCauseServerErrorAndPasswordHashNeverLeaks() throws Exception {
        mockMvc.perform(get("/api/books")
                        .param("query", "' OR '1'='1' --")
                        .with(httpBasic("sec_admin", "libraguard")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/users").with(httpBasic("sec_admin", "libraguard")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("passwordHash"))))
                .andExpect(content().string(not(containsString("$2a$"))));
    }
}
