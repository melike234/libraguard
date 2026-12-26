package com.libraguard.service;

import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.ReturnRequest;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Book;
import com.libraguard.model.Loan;
import com.libraguard.model.LoanStatus;
import com.libraguard.model.Member;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;
    private final MemberService memberService;

    public LoanService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            BookService bookService,
            MemberService memberService
    ) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public List<LoanResponse> listLoans(LoanStatus status) {
        LocalDate today = LocalDate.now();
        return loanRepository.findMatchingLoans(status)
                .stream()
                .map(loan -> LoanResponse.from(loan, today))
                .toList();
    }

    public List<LoanResponse> listLoansByMemberId(Long memberId) {
        LocalDate today = LocalDate.now();
        return loanRepository.findByMemberIdWithDetails(memberId)
                .stream()
                .map(loan -> LoanResponse.from(loan, today))
                .toList();
    }

    public List<LoanResponse> listLoansByMemberEmail(String email) {
        LocalDate today = LocalDate.now();
        return loanRepository.findByMemberEmailWithDetails(email)
                .stream()
                .map(loan -> LoanResponse.from(loan, today))
                .toList();
    }

    public List<LoanResponse> listOverdueLoans() {
        LocalDate today = LocalDate.now();
        return loanRepository.findOverdueActiveLoans(today)
                .stream()
                .map(loan -> LoanResponse.from(loan, today))
                .toList();
    }

    public LoanResponse getLoanById(Long id) {
        return LoanResponse.from(findEntityOrThrow(id), LocalDate.now());
    }

    public Loan findEntityOrThrow(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ödünç kaydı bulunamadı: id=" + id));
    }

    @Transactional
    public LoanResponse borrowBook(BorrowRequest request) {
        Book book = bookService.findEntityOrThrow(request.bookId());
        Member member = memberService.findEntityOrThrow(request.memberId());
        LocalDate borrowDate = request.borrowDate() != null ? request.borrowDate() : LocalDate.now();

        if (!member.isActive()) {
            throw new BusinessRuleException("Pasif durumdaki üye kitap ödünç alamaz");
        }

        if (loanRepository.existsByMemberIdAndStatusAndDueDateBefore(member.getId(), LoanStatus.ACTIVE, borrowDate)) {
            throw new BusinessRuleException("Gecikmiş kitabı bulunan üye yeni kitap ödünç alamaz");
        }

        // Aynı üyenin elinde aktif olarak bulunan bir kitabı ikinci kez ödünç almasını engeller
        if (loanRepository.existsByMemberIdAndBookIdAndStatus(member.getId(), book.getId(), LoanStatus.ACTIVE)) {
            throw new BusinessRuleException("Bu kitabı zaten ödünç aldınız; iade etmeden tekrar alamazsınız");
        }

        long activeCount = loanRepository.countByMemberIdAndStatus(member.getId(), LoanStatus.ACTIVE);
        if (activeCount >= LibraryPolicy.MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException(
                    "Bir üye aynı anda en fazla " + LibraryPolicy.MAX_ACTIVE_LOANS + " aktif kitap ödünç alabilir"
            );
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Kitabın müsait kopyası bulunmuyor");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        LocalDate dueDate = LibraryPolicy.calculateDueDate(borrowDate);
        Loan loan = new Loan(book, member, borrowDate, dueDate);
        return LoanResponse.from(loanRepository.save(loan), borrowDate);
    }

    @Transactional
    public LoanResponse returnBook(Long loanId, ReturnRequest request) {
        Loan loan = findEntityOrThrow(loanId);

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new BusinessRuleException("Bu ödünç kaydı zaten iade edilmiş");
        }

        LocalDate returnDate = (request != null && request.returnDate() != null)
                ? request.returnDate()
                : LocalDate.now();

        int fine = LibraryPolicy.calculateFine(loan.getDueDate(), returnDate);

        loan.setReturnDate(returnDate);
        loan.setStatus(LoanStatus.RETURNED);
        loan.setFineAmount(fine);

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return LoanResponse.from(loanRepository.save(loan), returnDate);
    }
}
