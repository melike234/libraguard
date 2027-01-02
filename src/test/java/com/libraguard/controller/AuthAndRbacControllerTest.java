package com.libraguard.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.libraguard.dto.AuthLoginRequest;
import com.libraguard.dto.AuthRegisterRequest;
import com.libraguard.dto.BookRequest;
import com.libraguard.dto.ChangeRoleRequest;
import com.libraguard.model.AppUser;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.BookRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthAndRbacControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private AppUser memberUser;

    @BeforeEach
    void seedUsers() {
        bookRepository.deleteAll();
        userRepository.deleteAll();
        String hash = passwordEncoder.encode("secret123");
        userRepository.save(new AppUser("admin_t", "Admin Test", "admin_t@test.local", hash, Role.ADMIN));
        userRepository.save(new AppUser("lib_t", "Librarian Test", "lib_t@test.local", hash, Role.LIBRARIAN));
        memberUser = userRepository.save(new AppUser("mem_t", "Member Test", "mem_t@test.local", hash, Role.MEMBER));
    }

    @AfterEach
    void cleanUp() {
        bookRepository.deleteAll();
        userRepository.deleteAll();
    }

    // Test: Kimliksiz API isteklerinin JSON formatında 401 döndürdüğünü test eder.
    @Test
    void unauthenticatedApiRequestsReturn401Json() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    // Test: Yeni kaydın MEMBER açtığını, şifreyi gizlediğini ve tekrarı reddettiğini test eder.
    @Test
    void registerCreatesMemberWithoutLeakingPasswordAndRejectsDuplicate() throws Exception {
        AuthRegisterRequest req = new AuthRegisterRequest("new_user", "New User", "new@test.local", "pass1234");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role", is("MEMBER")))
                .andExpect(content().string(not(containsString("pass1234"))))
                .andExpect(content().string(not(containsString("passwordHash"))));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    // Test: Yanlış şifrenin 401, doğru bilgilerin 200 döndürdüğünü test eder.
    @Test
    void loginRejectsWrongPasswordWith401AndAcceptsValidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthLoginRequest("mem_t", "wrong"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AuthLoginRequest("mem_t", "secret123"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username", is("mem_t")))
                .andExpect(jsonPath("$.role", is("MEMBER")));
    }

    // Test: MEMBER'ın kitap okuyabildiğini ama yazma, üye, ödünç ve admin uçlarında 403 aldığını test eder.
    @Test
    void memberCanReadBooksButGets403OnWriteMembersLoansAndAdmin() throws Exception {
        mockMvc.perform(get("/api/books").with(httpBasic("mem_t", "secret123")))
                .andExpect(status().isOk());

        BookRequest book = new BookRequest("Test", "Author", "9781234567890", "Cat", 1, 1);
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("mem_t", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status", is(403)));

        mockMvc.perform(get("/api/members").with(httpBasic("mem_t", "secret123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/loans").with(httpBasic("mem_t", "secret123")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/users").with(httpBasic("mem_t", "secret123")))
                .andExpect(status().isForbidden());
    }

    // Test: LIBRARIAN'ın kütüphane işlemlerini yapıp admin uçlarında 403 aldığını test eder.
    @Test
    void librarianCanManageBooksMembersAndLoansButGets403OnAdminEndpoints() throws Exception {
        BookRequest book = new BookRequest("Lib Book", "Author", "9781234567891", "Cat", 2, 2);
        mockMvc.perform(post("/api/books")
                        .with(httpBasic("lib_t", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(book)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/members").with(httpBasic("lib_t", "secret123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/loans").with(httpBasic("lib_t", "secret123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/admin/users").with(httpBasic("lib_t", "secret123")))
                .andExpect(status().isForbidden());
    }

    // Test: ADMIN'in kullanıcıları listeleyip bir kullanıcının rolünü değiştirebildiğini test eder.
    @Test
    void adminCanListUsersAndChangeRoleToLibrarian() throws Exception {
        mockMvc.perform(get("/api/admin/users").with(httpBasic("admin_t", "secret123")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("passwordHash"))));

        mockMvc.perform(put("/api/admin/users/{id}/role", memberUser.getId())
                        .with(httpBasic("admin_t", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ChangeRoleRequest(Role.LIBRARIAN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("LIBRARIAN")));

        // Rol degistikten sonra artik /api/members erisebilmeli
        mockMvc.perform(get("/api/members").with(httpBasic("mem_t", "secret123")))
                .andExpect(status().isOk());
    }
}
