package com.libraguard.controller;

import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.MemberRequest;
import com.libraguard.dto.MemberResponse;
import com.libraguard.dto.ReturnRequest;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.LoanStatus;
import com.libraguard.service.BookService;
import com.libraguard.service.LoanService;
import com.libraguard.service.MemberService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

@Controller
public class WebController {

    static final String SESSION_USER_KEY = "libraguardUser";
    static final String DEMO_USER = "admin";
    static final String DEMO_PASSWORD = "libraguard";

    private final BookService bookService;
    private final MemberService memberService;
    private final LoanService loanService;

    public WebController(BookService bookService, MemberService memberService, LoanService loanService) {
        this.bookService = bookService;
        this.memberService = memberService;
        this.loanService = loanService;
    }

    @GetMapping("/")
    public String root(HttpSession session) {
        return isLoggedIn(session) ? "redirect:/dashboard" : "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (isLoggedIn(session)) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (DEMO_USER.equals(username.trim()) && DEMO_PASSWORD.equals(password)) {
            session.setAttribute(SESSION_USER_KEY, username.trim());
            return "redirect:/dashboard";
        }
        redirectAttributes.addFlashAttribute("errorMessage", "Kullanıcı adı veya şifre hatalı.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        List<BookResponse> books = bookService.listBooks(null, null);
        List<MemberResponse> members = memberService.listMembers(null, null);
        List<LoanResponse> loans = loanService.listLoans(null);

        long totalCopies = books.stream().mapToInt(BookResponse::totalCopies).sum();
        long availableCopies = books.stream().mapToInt(BookResponse::availableCopies).sum();
        long activeMembers = members.stream().filter(MemberResponse::active).count();
        long activeLoans = loans.stream().filter(l -> l.status() == LoanStatus.ACTIVE).count();
        long overdueLoans = loans.stream().filter(LoanResponse::overdue).count();
        long totalFines = loans.stream().mapToInt(LoanResponse::fineAmount).sum();

        model.addAttribute("activePage", "dashboard");
        model.addAttribute("currentUser", session.getAttribute(SESSION_USER_KEY));
        model.addAttribute("bookCount", books.size());
        model.addAttribute("totalCopies", totalCopies);
        model.addAttribute("availableCopies", availableCopies);
        model.addAttribute("memberCount", members.size());
        model.addAttribute("activeMembers", activeMembers);
        model.addAttribute("activeLoans", activeLoans);
        model.addAttribute("overdueLoans", overdueLoans);
        model.addAttribute("totalFines", totalFines);
        model.addAttribute("recentLoans", loans.stream().limit(6).toList());
        return "dashboard";
    }

    @GetMapping("/books")
    public String booksPage(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            HttpSession session,
            Model model
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        List<BookResponse> allBooks = bookService.listBooks(null, null);
        Set<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (BookResponse b : allBooks) {
            categories.add(b.category());
        }

        model.addAttribute("activePage", "books");
        model.addAttribute("currentUser", session.getAttribute(SESSION_USER_KEY));
        model.addAttribute("books", bookService.listBooks(query, category));
        model.addAttribute("categories", categories);
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedCategory", category == null ? "" : category);
        return "books";
    }

    @PostMapping("/books")
    public String addBook(
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam String isbn,
            @RequestParam String category,
            @RequestParam Integer totalCopies,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            bookService.createBook(new BookRequest(title, author, isbn, category, totalCopies, totalCopies));
            redirectAttributes.addFlashAttribute("successMessage", "Kitap başarıyla eklendi.");
        } catch (BusinessRuleException | DuplicateResourceException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            bookService.deleteBook(id);
            redirectAttributes.addFlashAttribute("successMessage", "Kitap silindi.");
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/books";
    }

    @GetMapping("/members")
    public String membersPage(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Boolean active,
            HttpSession session,
            Model model
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        model.addAttribute("activePage", "members");
        model.addAttribute("currentUser", session.getAttribute(SESSION_USER_KEY));
        model.addAttribute("members", memberService.listMembers(query, active));
        model.addAttribute("query", query == null ? "" : query);
        model.addAttribute("selectedActive", active);
        return "members";
    }

    @PostMapping("/members")
    public String addMember(
            @RequestParam String fullName,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            memberService.createMember(new MemberRequest(fullName, email, true));
            redirectAttributes.addFlashAttribute("successMessage", "Üye başarıyla eklendi.");
        } catch (DuplicateResourceException | BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }

    @PostMapping("/members/{id}/status")
    public String toggleMemberStatus(
            @PathVariable Long id,
            @RequestParam boolean active,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            memberService.updateMemberStatus(id, active);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    active ? "Üye aktif edildi." : "Üye pasif durumuna alındı."
            );
        } catch (ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }

    @GetMapping("/loans")
    public String loansPage(
            @RequestParam(required = false) LoanStatus status,
            HttpSession session,
            Model model
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        model.addAttribute("activePage", "loans");
        model.addAttribute("currentUser", session.getAttribute(SESSION_USER_KEY));
        model.addAttribute("loans", loanService.listLoans(status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("books", bookService.listBooks(null, null));
        model.addAttribute("members", memberService.listMembers(null, null));
        return "loans";
    }

    @PostMapping("/loans/borrow")
    public String borrowBook(
            @RequestParam Long bookId,
            @RequestParam Long memberId,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            LoanResponse loan = loanService.borrowBook(new BorrowRequest(bookId, memberId, LocalDate.now()));
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Ödünç verildi. Son teslim tarihi: " + loan.dueDate()
            );
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/loans";
    }

    @PostMapping("/loans/{id}/return")
    public String returnBook(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }
        try {
            LoanResponse loan = loanService.returnBook(id, new ReturnRequest(LocalDate.now()));
            if (loan.fineAmount() > 0) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Kitap iade alındı. Gecikme cezası: " + loan.fineAmount() + " TL"
                );
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Kitap zamanında iade alındı (0 TL ceza).");
            }
        } catch (BusinessRuleException | ResourceNotFoundException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/loans";
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute(SESSION_USER_KEY) != null;
    }
}
