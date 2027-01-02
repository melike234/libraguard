package com.libraguard.controller;

import com.libraguard.model.AppUser;
import com.libraguard.model.Book;
import com.libraguard.model.Feedback;
import com.libraguard.model.FeedbackType;
import com.libraguard.model.Loan;
import com.libraguard.model.Member;
import com.libraguard.model.Reservation;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.FeedbackRepository;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.MemberRepository;
import com.libraguard.repository.ReservationRepository;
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
    private ReservationRepository reservationRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private Book book;
    private Member member;
    private AppUser adminUser;
    private AppUser memberUser;

    @BeforeEach
    void setUp() {
        feedbackRepository.deleteAll();
        reservationRepository.deleteAll();
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        userRepository.deleteAll();

        String hash = passwordEncoder.encode("secret123");
        adminUser = userRepository.save(new AppUser("admin_w", "Admin Web", "admin_w@test.local", hash, Role.ADMIN));
        userRepository.save(new AppUser("lib_w", "Lib Web", "lib_w@test.local", hash, Role.LIBRARIAN));
        memberUser = userRepository.save(new AppUser("mem_w", "Member Web", "mem_w@test.local", hash, Role.MEMBER));

        book = bookRepository.save(new Book("Test Kitap", "Yazar", "9781111111111", "Yazilim", 3, 2));
        member = memberRepository.save(new Member("Member Web", "mem_w@test.local", true));
        loanRepository.save(new Loan(book, member, LocalDate.now().minusDays(20), LocalDate.now().minusDays(6)));
    }

    @AfterEach
    void tearDown() {
        feedbackRepository.deleteAll();
        reservationRepository.deleteAll();
        loanRepository.deleteAll();
        bookRepository.deleteAll();
        memberRepository.deleteAll();
        userRepository.deleteAll();
    }

    // Test: Kayıt sayfasının herkese açık olduğunu ve yeni üye hesabı oluşturduğunu test eder.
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

    // Test: ADMIN'in kitap detay, yeni kitap ve düzenleme formlarını açabildiğini test eder.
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

    // Test: ADMIN'in üye detayı ve gecikmiş kitaplar sayfalarını açabildiğini test eder.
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

    // Test: ADMIN'in kullanıcılar, raporlar ekranlarını açıp rol değiştirebildiğini test eder.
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

    // Test: LIBRARIAN'ın admin web sayfalarına girmeye çalışınca 403 aldığını test eder.
    @Test
    @WithMockUser(username = "lib_w", roles = "LIBRARIAN")
    void librarianGetsForbiddenOnAdminWebPages() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/admin/reports"))
                .andExpect(status().isForbidden());
    }

    // Test: MEMBER'ın kendi ödünçleri, profili ve 403 sayfasını görüntüleyebildiğini test eder.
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

    // Test: Üyenin profil ekranından kendi şifresini değiştirebildiğini test eder.
    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberCanChangeOwnPassword() throws Exception {
        mockMvc.perform(post("/profile/password").with(csrf())
                        .param("currentPassword", "secret123")
                        .param("newPassword", "yeniSifre99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));
    }

    // Test: Üyenin Şikayet & Öneri formunu gönderip listeleyebildiğini test eder.
    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberCanSubmitAndViewFeedback() throws Exception {
        mockMvc.perform(get("/feedback"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Şikayet")));

        mockMvc.perform(post("/feedback").with(csrf())
                        .param("type", "COMPLAINT")
                        .param("category", "Stok Yetersizliği")
                        .param("subject", "Test Sikayet")
                        .param("message", "Ek kopya gerekiyor"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/feedback"));
    }

    // Test: ADMIN'in şikayet/öneriye yanıt verip pasif üyeyi aktif edebildiğini test eder.
    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanViewAndRespondToFeedbackAndActivatePassiveMember() throws Exception {
        member.setActive(false);
        memberRepository.save(member);
        Feedback fb = feedbackRepository.save(new Feedback(
                FeedbackType.SUGGESTION,
                GlobalModelAttributes.ACTIVATION_CATEGORY,
                "Aktivasyon Talebi",
                "Hesabimi aktiflestirin",
                member.getFullName(),
                member.getEmail()
        ));

        mockMvc.perform(get("/admin/feedback").param("tab", "all"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Aktivasyon Talebi")));

        mockMvc.perform(post("/admin/feedback/" + fb.getId() + "/respond").with(csrf())
                        .param("status", "IN_PROGRESS")
                        .param("adminReply", "Inceleniyor")
                        .param("tab", "suggestions"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/feedback?tab=suggestions"));

        mockMvc.perform(post("/admin/feedback/" + fb.getId() + "/activate-member").with(csrf())
                        .param("tab", "all"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/feedback?tab=all"));
    }

    // Test: ADMIN'in stok artırabildiğini ama kendi ADMIN yetkisini düşüremediğini test eder.
    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanRestockBookAndCannotDemoteOwnRole() throws Exception {
        mockMvc.perform(post("/admin/books/" + book.getId() + "/restock").with(csrf())
                        .param("addCopies", "4")
                        .param("redirectTo", "/admin/reports"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/reports"));

        mockMvc.perform(post("/admin/users/" + adminUser.getId() + "/role").with(csrf())
                        .param("role", "MEMBER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/users"));
    }

    // Test: Üyenin aktiflik talebi gönderebildiğini, tükenen kitabı rezerve edip iptal edebildiğini test eder.
    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberCanRequestActivationAndReserveAndCancelDepletedBook() throws Exception {
        mockMvc.perform(post("/profile/request-activation").with(csrf())
                        .param("redirectTo", "/profile"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/profile"));

        Book depleted = bookRepository.save(new Book("Tukenen", "Yazar", "9782222222222", "Roman", 1, 0));
        mockMvc.perform(post("/books/" + depleted.getId() + "/reserve").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        Reservation res = reservationRepository.findAll().get(0);
        mockMvc.perform(post("/reservations/" + res.getId() + "/cancel").with(csrf())
                        .param("redirectTo", "/my-loans"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/my-loans"));
    }

    // Test: Üyenin katalogdan kendi kendine ödünç alma işleminin çalıştığını test eder.
    @Test
    @WithMockUser(username = "mem_w", roles = "MEMBER")
    void memberSelfBorrowRedirectsToBooks() throws Exception {
        loanRepository.deleteAll();
        Book fresh = bookRepository.save(new Book("Yeni Kitap", "Yazar", "9783333333333", "Bilim", 2, 2));
        mockMvc.perform(post("/books/" + fresh.getId() + "/borrow").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));
    }

    // Test: ADMIN'in İşlem Geçmişi (Audit Log) ekranını görüntüleyebildiğini test eder.
    @Test
    @WithMockUser(username = "admin_w", roles = "ADMIN")
    void adminCanViewAuditLogsPage() throws Exception {
        mockMvc.perform(get("/admin/audit-logs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("İşlem Geçmişi")));
    }
}
