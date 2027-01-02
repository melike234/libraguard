package com.libraguard.controller;

import com.libraguard.dto.AuthRegisterRequest;
import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.MemberResponse;
import com.libraguard.dto.UserResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.model.FeedbackType;
import com.libraguard.model.Member;
import com.libraguard.model.Role;
import com.libraguard.service.AdminAnalyticsService;
import com.libraguard.service.AuditLogService;
import com.libraguard.service.AuthService;
import com.libraguard.service.BookService;
import com.libraguard.service.FeedbackService;
import com.libraguard.service.LoanService;
import com.libraguard.service.MemberService;
import com.libraguard.service.ReservationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ExtendedWebController {

    private final AuthService authService;
    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;
    private final ReservationService reservationService;
    private final FeedbackService feedbackService;
    private final AdminAnalyticsService analyticsService;
    private final AuditLogService auditLogService;

    public ExtendedWebController(
            AuthService authService,
            BookService bookService,
            MemberService memberService,
            LoanService loanService,
            ReservationService reservationService,
            FeedbackService feedbackService,
            AdminAnalyticsService analyticsService,
            AuditLogService auditLogService
    ) {
        this.authService = authService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
        this.reservationService = reservationService;
        this.feedbackService = feedbackService;
        this.analyticsService = analyticsService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(
            @RequestParam String username,
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.register(new AuthRegisterRequest(username, fullName, email, password));
            redirectAttributes.addFlashAttribute("successMessage", "Kayıt tamamlandı. Giriş yapabilirsiniz.");
            return "redirect:/login";
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Authentication auth, Model model) {
        populateUser(model, auth, "books");
        model.addAttribute("book", bookService.getBookById(id));
        boolean alreadyBorrowed = false;
        boolean alreadyReserved = false;
        if (auth != null) {
            try {
                UserResponse me = authService.getByUsername(auth.getName());
                alreadyBorrowed = loanService.listLoansByMemberEmail(me.email()).stream()
                        .anyMatch(l -> l.bookId().equals(id) && l.status() == com.libraguard.model.LoanStatus.ACTIVE);
                alreadyReserved = reservationService.listByMemberEmail(me.email()).stream()
                        .anyMatch(r -> r.bookId().equals(id) && r.status() == com.libraguard.model.ReservationStatus.WAITING);
            } catch (ResourceNotFoundException ignored) {
            }
        }
        model.addAttribute("alreadyBorrowed", alreadyBorrowed);
        model.addAttribute("alreadyReserved", alreadyReserved);
        return "book-detail";
    }

    @GetMapping("/books/new")
    public String newBookForm(Authentication auth, Model model) {
        populateUser(model, auth, "books");
        model.addAttribute("book", null);
        return "book-form";
    }

    @GetMapping("/books/{id}/edit")
    public String editBookForm(@PathVariable Long id, Authentication auth, Model model) {
        populateUser(model, auth, "books");
        model.addAttribute("book", bookService.getBookById(id));
        return "book-form";
    }

    @PostMapping("/books/{id}/edit")
    public String updateBook(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam String isbn,
            @RequestParam String category,
            @RequestParam Integer totalCopies,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String quote,
            RedirectAttributes redirectAttributes
    ) {
        try {
            bookService.updateBook(id, new BookRequest(title, author, isbn, category, totalCopies, null, description, quote));
            redirectAttributes.addFlashAttribute("successMessage", "Kitap bilgileri güncellendi.");
            return "redirect:/books/" + id;
        } catch (BusinessRuleException | DuplicateResourceException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/books/" + id + "/edit";
        }
    }

    @GetMapping("/members/{id}")
    public String memberDetail(@PathVariable Long id, Authentication auth, Model model) {
        MemberResponse member = memberService.getMemberById(id);
        List<LoanResponse> loans = loanService.listLoansByMemberId(id);
        int totalFine = loans.stream().mapToInt(LoanResponse::fineAmount).sum();

        populateUser(model, auth, "members");
        model.addAttribute("member", member);
        model.addAttribute("loans", loans);
        model.addAttribute("totalFine", totalFine);
        return "member-detail";
    }

    @GetMapping("/loans/overdue")
    public String overdueLoansPage(Authentication auth, Model model) {
        populateUser(model, auth, "overdue");
        model.addAttribute("loans", loanService.listOverdueLoans());
        return "loans-overdue";
    }

    @GetMapping("/my-loans")
    public String myLoansPage(Authentication auth, Model model) {
        UserResponse user = authService.getByUsername(auth.getName());
        List<LoanResponse> loans = loanService.listLoansByMemberEmail(user.email());
        var reservations = reservationService.listByMemberEmail(user.email());
        long waitingReservationCount = reservations.stream()
                .filter(r -> r.status() == com.libraguard.model.ReservationStatus.WAITING)
                .count();
        int totalFine = loans.stream().mapToInt(LoanResponse::fineAmount).sum();

        populateUser(model, auth, "my-loans");
        model.addAttribute("loans", loans);
        model.addAttribute("reservations", reservations);
        model.addAttribute("waitingReservationCount", waitingReservationCount);
        model.addAttribute("totalFine", totalFine);
        return "my-loans";
    }

    @PostMapping("/books/{id}/borrow")
    public String selfBorrowBook(
            @PathVariable Long id,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserResponse user = authService.getByUsername(auth.getName());
            Member member = memberService.findOrCreateByEmail(user.fullName(), user.email());
            LoanResponse loan = loanService.borrowBook(new BorrowRequest(id, member.getId(), LocalDate.now()));
            reservationService.completeWaitingReservationIfPresent(id, member.getId());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Kitap ödünç alındı! Son teslim tarihi: " + loan.dueDate()
            );
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/reserve")
    public String reserveBook(
            @PathVariable Long id,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate targetDate,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserResponse user = authService.getByUsername(auth.getName());
            Member member = memberService.findOrCreateByEmail(user.fullName(), user.email());
            var saved = reservationService.reserveBook(id, member.getId(), targetDate);
            auditLogService.record(auth.getName(), "REZERVASYON", saved.bookTitle(),
                    "Hedef tarih: " + saved.targetDate() + " için rezervasyon oluşturuldu");
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Kitap " + saved.targetDate() + " tarihi için rezerve edildi! Ödünçlerim sayfasından takip edebilirsiniz."
            );
        } catch (BusinessRuleException | DuplicateResourceException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping("/reservations/{id}/cancel")
    public String cancelReservation(
            @PathVariable Long id,
            @RequestParam(defaultValue = "/my-loans") String redirectTo,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserResponse user = authService.getByUsername(auth.getName());
            boolean isStaff = auth.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_LIBRARIAN"));
            reservationService.cancelReservation(id, user.email(), isStaff);
            redirectAttributes.addFlashAttribute("successMessage", "Rezervasyon iptal edildi.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        String safeTarget = ("/loans".equals(redirectTo) || "/my-loans".equals(redirectTo)) ? redirectTo : "/my-loans";
        return "redirect:" + safeTarget;
    }

    @GetMapping("/profile")
    public String profilePage(Authentication auth, Model model) {
        populateUser(model, auth, "profile");
        model.addAttribute("user", authService.getByUsername(auth.getName()));
        return "profile";
    }

    @PostMapping("/profile/password")
    public String updatePassword(
            Authentication auth,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.changePassword(auth.getName(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Şifreniz başarıyla güncellendi.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/request-activation")
    public String requestActivation(
            Authentication auth,
            @RequestParam(defaultValue = "/dashboard") String redirectTo,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserResponse me = authService.getByUsername(auth.getName());
            boolean alreadyOpen = feedbackService.listByUserEmail(me.email()).stream()
                    .anyMatch(f -> GlobalModelAttributes.ACTIVATION_CATEGORY.equals(f.getCategory())
                            && f.getStatus() != FeedbackStatus.RESOLVED);
            if (alreadyOpen) {
                redirectAttributes.addFlashAttribute("errorMessage", "Zaten bekleyen bir aktiflik talebiniz var.");
            } else {
                feedbackService.create(
                        FeedbackType.SUGGESTION,
                        GlobalModelAttributes.ACTIVATION_CATEGORY,
                        "Üyelik yeniden aktifleştirme talebi (" + me.fullName() + ")",
                        "Pasif durumdaki üyeliğimin tekrar aktif hale getirilmesini talep ediyorum.",
                        me.fullName(),
                        me.email()
                );
                redirectAttributes.addFlashAttribute(
                        "successMessage",
                        "Aktiflik talebiniz yöneticiye iletildi. Onaylandığında tekrar kitap ödünç alabilirsiniz."
                );
            }
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        String safeTarget = ("/profile".equals(redirectTo) || "/books".equals(redirectTo) || "/dashboard".equals(redirectTo))
                ? redirectTo : "/dashboard";
        return "redirect:" + safeTarget;
    }

    @PostMapping("/admin/feedback/{id}/activate-member")
    public String adminActivateMemberFromFeedback(
            @PathVariable Long id,
            @RequestParam(defaultValue = "all") String tab,
            RedirectAttributes redirectAttributes
    ) {
        try {
            var fb = feedbackService.listAll().stream()
                    .filter(f -> f.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("Bildirim bulunamadı: " + id));
            Member member = memberService.findOrCreateByEmail(fb.getUserName(), fb.getUserEmail());
            memberService.updateMemberStatus(member.getId(), true);
            feedbackService.respond(id, FeedbackStatus.RESOLVED,
                    "Üyeliğiniz yönetici tarafından aktif hale getirildi. Artık kitap ödünç alabilirsiniz.");
            auditLogService.record("admin", "UYE_AKTIF", member.getFullName(), "Pasif üyelik aktivasyon talebi onaylandı");
            redirectAttributes.addFlashAttribute("successMessage",
                    member.getFullName() + " aktif hale getirildi ve talebi çözüldü olarak işaretlendi.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        String safeTab = ("complaints".equals(tab) || "suggestions".equals(tab)) ? tab : "all";
        return "redirect:/admin/feedback?tab=" + safeTab;
    }

    @GetMapping("/admin/users")
    public String adminUsersPage(Authentication auth, Model model) {
        populateUser(model, auth, "admin-users");
        model.addAttribute("users", authService.listUsers());
        model.addAttribute("roles", Role.values());
        return "admin-users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String adminChangeRole(
            @PathVariable Long id,
            @RequestParam Role role,
            Authentication auth,
            RedirectAttributes redirectAttributes
    ) {
        try {
            if (auth != null) {
                UserResponse me = authService.getByUsername(auth.getName());
                if (me.id().equals(id) && role != Role.ADMIN) {
                    redirectAttributes.addFlashAttribute("errorMessage", "Kendi yönetici (ADMIN) yetkinizi kaldıramazsınız.");
                    return "redirect:/admin/users";
                }
            }
            authService.changeRole(id, role);
            auditLogService.record(auth != null ? auth.getName() : "admin", "ROL_DEGISIKLIGI",
                    "Kullanıcı #" + id, "Yeni rol: " + role.name());
            redirectAttributes.addFlashAttribute("successMessage", "Kullanıcı rolü güncellendi.");
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/admin/reports")
    public String adminReportsPage(Authentication auth, Model model) {
        List<BookResponse> books = bookService.listBooks(null, null);
        List<LoanResponse> loans = loanService.listLoans(null);
        List<LoanResponse> overdue = loanService.listOverdueLoans();

        Map<String, Long> categoryCounts = analyticsService.getCategoryDistribution();
        Map<String, Long> topBooks = analyticsService.getTopDemandedBooks(8);
        Map<String, Long> topFavorites = analyticsService.getTopFavoritedBooks(8);

        int totalFines = loans.stream().mapToInt(LoanResponse::fineAmount).sum();
        int totalCopies = books.stream().mapToInt(BookResponse::totalCopies).sum();
        int availableCopies = books.stream().mapToInt(BookResponse::availableCopies).sum();

        populateUser(model, auth, "admin-reports");
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("categoryLabels", List.copyOf(categoryCounts.keySet()));
        model.addAttribute("categoryValues", List.copyOf(categoryCounts.values()));
        model.addAttribute("topBookLabels", List.copyOf(topBooks.keySet()));
        model.addAttribute("topBookValues", List.copyOf(topBooks.values()));
        model.addAttribute("topFavLabels", List.copyOf(topFavorites.keySet()));
        model.addAttribute("topFavValues", List.copyOf(topFavorites.values()));
        model.addAttribute("stockAlerts", analyticsService.getStockAlerts());
        model.addAttribute("feedbackAnalytics", feedbackService.buildAnalytics());
        model.addAttribute("totalBooks", books.size());
        model.addAttribute("totalCopies", totalCopies);
        model.addAttribute("availableCopies", availableCopies);
        model.addAttribute("borrowedCopies", totalCopies - availableCopies);
        model.addAttribute("totalLoans", loans.size());
        model.addAttribute("overdueCount", overdue.size());
        model.addAttribute("totalFines", totalFines);
        return "admin-reports";
    }

    @PostMapping("/admin/books/{id}/restock")
    public String adminRestockBook(
            @PathVariable Long id,
            @RequestParam(defaultValue = "2") int addCopies,
            @RequestParam(defaultValue = "/dashboard") String redirectTo,
            RedirectAttributes redirectAttributes
    ) {
        try {
            BookResponse updated = bookService.restockBook(id, addCopies);
            auditLogService.record("admin", "STOK_ARTIRIM", updated.title(),
                    "+" + addCopies + " kopya eklendi (Toplam: " + updated.totalCopies() + ")");
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "'" + updated.title() + "' için +" + addCopies + " kopya eklendi (Yeni rafta: " + updated.availableCopies() + ")."
            );
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        String safeTarget = ("/admin/reports".equals(redirectTo)
                || "/admin/stock".equals(redirectTo)
                || "/dashboard".equals(redirectTo)) ? redirectTo : "/admin/stock";
        return "redirect:" + safeTarget;
    }

    @GetMapping("/admin/stock")
    public String adminStockPage(Authentication auth, Model model) {
        populateUser(model, auth, "admin-stock");
        model.addAttribute("stockAlerts", analyticsService.getStockAlerts());
        model.addAttribute("books", bookService.listBooks(null, null));
        return "admin-stock";
    }

    @GetMapping("/feedback")
    public String memberFeedbackPage(Authentication auth, Model model) {
        populateUser(model, auth, "feedback");
        UserResponse me = authService.getByUsername(auth.getName());
        model.addAttribute("myFeedbacks", feedbackService.listByUserEmail(me.email()));
        return "feedback";
    }

    @PostMapping("/feedback")
    public String submitFeedback(
            Authentication auth,
            @RequestParam FeedbackType type,
            @RequestParam String category,
            @RequestParam String subject,
            @RequestParam String message,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserResponse me = authService.getByUsername(auth.getName());
            feedbackService.create(type, category, subject, message, me.fullName(), me.email());
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    type == FeedbackType.COMPLAINT
                            ? "Şikayetiniz yöneticiye iletildi. İnceleme sonrası buradan yanıt görebilirsiniz."
                            : "Öneriniz yöneticiye iletildi. Katkınız için teşekkürler!"
            );
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/feedback";
    }

    @GetMapping("/admin/feedback")
    public String adminFeedbackPage(
            @RequestParam(defaultValue = "all") String tab,
            Authentication auth,
            Model model
    ) {
        populateUser(model, auth, "admin-feedback");
        model.addAttribute("activeTab", tab);
        model.addAttribute("complaints", feedbackService.listByType(FeedbackType.COMPLAINT));
        model.addAttribute("suggestions", feedbackService.listByType(FeedbackType.SUGGESTION));
        model.addAttribute("analytics", feedbackService.buildAnalytics());
        model.addAttribute("statuses", FeedbackStatus.values());
        return "admin-feedback";
    }

    @PostMapping("/admin/feedback/{id}/respond")
    public String adminRespondFeedback(
            @PathVariable Long id,
            @RequestParam FeedbackStatus status,
            @RequestParam(required = false) String adminReply,
            @RequestParam(defaultValue = "all") String tab,
            RedirectAttributes redirectAttributes
    ) {
        try {
            feedbackService.respond(id, status, adminReply);
            auditLogService.record("admin", "GERI_BILDIRIM_YANIT", "Bildirim #" + id, "Durum: " + status.name());
            redirectAttributes.addFlashAttribute("successMessage", "Geri bildirim yanıtı ve durumu güncellendi.");
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        String safeTab = ("complaints".equals(tab) || "suggestions".equals(tab)) ? tab : "all";
        return "redirect:/admin/feedback?tab=" + safeTab;
    }

    @GetMapping("/admin/audit-logs")
    public String adminAuditLogsPage(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String action,
            Authentication auth,
            Model model
    ) {
        populateUser(model, auth, "admin-audit-logs");
        String selectedRole = role == null ? "" : role.trim().toUpperCase(java.util.Locale.ROOT);
        String selectedActor = actor == null ? "" : actor.trim();
        String selectedAction = action == null ? "" : action.trim();

        java.util.Map<String, String> actorRoleMap = new java.util.LinkedHashMap<>();
        java.util.Map<String, String> actorNameMap = new java.util.LinkedHashMap<>();
        actorRoleMap.put("system", "SYSTEM");
        actorNameMap.put("system", "Sistem");
        for (UserResponse u : authService.listUsers()) {
            actorRoleMap.put(u.username().toLowerCase(java.util.Locale.ROOT), u.role().name());
            actorNameMap.put(u.username().toLowerCase(java.util.Locale.ROOT), u.fullName());
        }

        List<com.libraguard.model.AuditLog> allLogs = auditLogService.listRecent(selectedAction);

        long countAll = allLogs.size();
        long countAdmin = allLogs.stream().filter(l -> "ADMIN".equals(actorRoleMap.getOrDefault(l.getActor().toLowerCase(java.util.Locale.ROOT), "SYSTEM"))).count();
        long countLibrarian = allLogs.stream().filter(l -> "LIBRARIAN".equals(actorRoleMap.getOrDefault(l.getActor().toLowerCase(java.util.Locale.ROOT), "SYSTEM"))).count();
        long countMember = allLogs.stream().filter(l -> "MEMBER".equals(actorRoleMap.getOrDefault(l.getActor().toLowerCase(java.util.Locale.ROOT), "SYSTEM"))).count();
        long countSystem = allLogs.stream().filter(l -> "SYSTEM".equals(actorRoleMap.getOrDefault(l.getActor().toLowerCase(java.util.Locale.ROOT), "SYSTEM"))).count();

        List<com.libraguard.model.AuditLog> roleFiltered = allLogs.stream()
                .filter(l -> selectedRole.isEmpty()
                        || selectedRole.equals(actorRoleMap.getOrDefault(l.getActor().toLowerCase(java.util.Locale.ROOT), "SYSTEM")))
                .toList();

        List<String> availableActors = roleFiltered.stream()
                .map(com.libraguard.model.AuditLog::getActor)
                .distinct()
                .toList();

        List<com.libraguard.model.AuditLog> filteredLogs = roleFiltered.stream()
                .filter(l -> selectedActor.isEmpty() || l.getActor().equalsIgnoreCase(selectedActor))
                .toList();

        model.addAttribute("logs", filteredLogs);
        model.addAttribute("actorRoleMap", actorRoleMap);
        model.addAttribute("actorNameMap", actorNameMap);
        model.addAttribute("availableActors", availableActors);
        model.addAttribute("selectedRole", selectedRole);
        model.addAttribute("selectedActor", selectedActor);
        model.addAttribute("selectedAction", selectedAction);
        model.addAttribute("countAll", countAll);
        model.addAttribute("countAdmin", countAdmin);
        model.addAttribute("countLibrarian", countLibrarian);
        model.addAttribute("countMember", countMember);
        model.addAttribute("countSystem", countSystem);
        return "admin-audit-logs";
    }

    @GetMapping("/access-denied")
    public String accessDeniedPage(Authentication auth, Model model) {
        populateUser(model, auth, "");
        return "access-denied";
    }

    private void populateUser(Model model, Authentication auth, String activePage) {
        model.addAttribute("activePage", activePage);
        model.addAttribute("currentUser", auth != null ? auth.getName() : "");
        String role = "";
        if (auth != null) {
            role = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(a -> a.replace("ROLE_", ""))
                    .findFirst()
                    .orElse("");
        }
        model.addAttribute("currentRole", role);
    }
}
