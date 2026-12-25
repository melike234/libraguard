package com.libraguard.controller;

import com.libraguard.dto.AuthRegisterRequest;
import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.MemberResponse;
import com.libraguard.dto.UserResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Role;
import com.libraguard.service.AuthService;
import com.libraguard.service.BookService;
import com.libraguard.service.LoanService;
import com.libraguard.service.MemberService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class ExtendedWebController {

    private final AuthService authService;
    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;

    public ExtendedWebController(
            AuthService authService,
            BookService bookService,
            MemberService memberService,
            LoanService loanService
    ) {
        this.authService = authService;
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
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
            RedirectAttributes redirectAttributes
    ) {
        try {
            bookService.updateBook(id, new BookRequest(title, author, isbn, category, totalCopies, null));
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
        int totalFine = loans.stream().mapToInt(LoanResponse::fineAmount).sum();

        populateUser(model, auth, "my-loans");
        model.addAttribute("loans", loans);
        model.addAttribute("totalFine", totalFine);
        return "my-loans";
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
            RedirectAttributes redirectAttributes
    ) {
        try {
            authService.changeRole(id, role);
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

        Map<String, Long> categoryCounts = new LinkedHashMap<>();
        for (BookResponse b : books) {
            categoryCounts.merge(b.category(), 1L, Long::sum);
        }

        int totalFines = loans.stream().mapToInt(LoanResponse::fineAmount).sum();
        int totalCopies = books.stream().mapToInt(BookResponse::totalCopies).sum();
        int availableCopies = books.stream().mapToInt(BookResponse::availableCopies).sum();

        populateUser(model, auth, "admin-reports");
        model.addAttribute("categoryCounts", categoryCounts);
        model.addAttribute("totalBooks", books.size());
        model.addAttribute("totalCopies", totalCopies);
        model.addAttribute("availableCopies", availableCopies);
        model.addAttribute("borrowedCopies", totalCopies - availableCopies);
        model.addAttribute("totalLoans", loans.size());
        model.addAttribute("overdueCount", overdue.size());
        model.addAttribute("totalFines", totalFines);
        return "admin-reports";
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
