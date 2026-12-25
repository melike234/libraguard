package com.libraguard.controller;

import com.libraguard.model.AppUser;
import com.libraguard.model.Book;
import com.libraguard.model.Loan;
import com.libraguard.model.Member;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ExtendedWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Book book;
    private Member member;
    private AppUser memberUser;

    @BeforeEach
    void setUp() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        userRepository.deleteAll();

        String hash = passwordEncoder.encode("secret123");
        userRepository.save(new AppUser("admin_w", "Admin Web", "admin_w@test.local", hash, Role.ADMIN));
        userRepository.save(new AppUser("lib_w", "Lib Web", "lib_w@test.local", hash, Role.LIBRARIAN));
        memberUser = userRepository.save(new AppUser("mem_w", "Member Web", "mem_w@test.local", hash, Role.MEMBER));

        book = bookRepository.save(new Book("Test Kitap", "Yazar", "9781111111111", "Yazilim", 3, 2));
        member = memberRepository.save(new Member("Member Web", "mem_w@test.local", true));
        loanRepository.save(new Loan(book, member, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6)));
    }

    @AfterEach
    void tearDown() {
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerPageIsPublicAndCreatesNewMember() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yeni Üye Kaydı")));

        mockMvc.perform(post("/register").with(csrf())
                        .param("username", "brandnew")
                        .param("fullName", "Brand New")
                        .param("email", "brandnew@test.local")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanViewBookDetailNewAndEditForms() throws Exception {
        mockMvc.perform(get("/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Kitap")));

        mockMvc.perform(get("/books/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yeni Kitap Ekle")));

        mockMvc.perform(get("/books/{id}/edit", book.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kitap Düzenle")));
    }

    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanViewMemberDetailAndOverdueLoans() throws Exception {
        mockMvc.perform(get("/members/{id}", member.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ödünç Geçmişi")));

        mockMvc.perform(get("/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Gecikmiş Kitaplar")));
    }

    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanViewUsersAndReportsAndChangeRole() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kullanıcı &amp; Rol Yönetimi")));

        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Yönetim Raporları")));

        mockMvc.perform(post("/admin/users/{id}/role", memberUser.getId()).with(csrf())
                        .param("role", "LIBRARIAN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    @Test
    @WithMockUser(username = "lib_w", roles = "LIBRARIAN")
    void librarianGetsForbiddenOnAdminWebPages() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberCanViewOwnLoansAndProfileAndAccessDeniedPage() throws Exception {
        mockMvc.perform(get("/my-loans"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Test Kitap")));

        mockMvc.perform(get("/profile"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Şifre Değiştir")));

        mockMvc.perform(get("/access-denied"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("403")));
    }

    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberCanChangeOwnPassword() throws Exception {
        mockMvc.perform(post("/profile/password").with(csrf())
                        .param("currentPassword", "secret123")
                        .param("newPassword", "yeniSifre99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }
}
