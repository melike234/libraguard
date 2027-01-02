package com.libraguard.unit;

import com.libraguard.service.*;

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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BookService bookService;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private LoanService loanService;

    private Book sampleBook(int availableCopies) {
        Book book = new Book("Test Kitabi", "Yazar", "9780000000100", "Yazilim", 3, availableCopies);
        book.setId(1L);
        return book;
    }

    private Member sampleMember(boolean active) {
        Member member = new Member("Ayse Yilmaz", "ayse@example.com", active);
        member.setId(10L);
        return member;
    }

    // Test: Ödünç verildiğinde stoğun 1 azaldığını ve teslim tarihinin +14 gün olduğunu test eder.
    @Test
    void borrowBook_decrementsStockAndSetsFourteenDayDueDate() {
        Book book = sampleBook(2);
        Member member = sampleMember(true);
        LocalDate borrowDate = LocalDate.of(2026, 3, 1);

        when(bookService.findEntityOrThrow(1L)).thenReturn(book);
        when(memberService.findEntityOrThrow(10L)).thenReturn(member);
        when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanStatus.ACTIVE, borrowDate))
                .thenReturn(false);
        when(loanRepository.countByMemberIdAndStatus(10L, LoanStatus.ACTIVE)).thenReturn(1L);
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        LoanResponse res = loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate));

        assertThat(res.id()).isEqualTo(100L);
        assertThat(res.status()).isEqualTo(LoanStatus.ACTIVE);
        assertThat(res.dueDate()).isEqualTo(LocalDate.of(2026, 3, 15));
        assertThat(res.fineAmount()).isZero();
        assertThat(book.getAvailableCopies()).isEqualTo(1);
        verify(bookRepository).save(book);
    }

    // Test: Pasif durumdaki üyenin kitap ödünç alamadığını test eder.
    @Test
    void borrowBook_rejectsInactiveMember() {
        when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(2));
        when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(false));

        assertThatThrownBy(() -> loanService.borrowBook(new BorrowRequest(1L, 10L, LocalDate.of(2026, 3, 1))))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Gecikmiş kitabı bulunan üyenin yeni kitap alamadığını test eder.
    @Test
    void borrowBook_rejectsMemberWithOverdueLoan() {
        LocalDate borrowDate = LocalDate.of(2026, 3, 1);
        when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(2));
        when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(true));
        when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanStatus.ACTIVE, borrowDate))
                .thenReturn(true);

        assertThatThrownBy(() -> loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate)))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Halihazırda 3 aktif kitabı olan üyenin 4. kitabı alamadığını test eder.
    @Test
    void borrowBook_rejectsWhenMemberAlreadyHasThreeActiveLoans() {
        LocalDate borrowDate = LocalDate.of(2026, 3, 1);
        when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(2));
        when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(true));
        when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanStatus.ACTIVE, borrowDate))
                .thenReturn(false);
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(10L, 1L, LoanStatus.ACTIVE)).thenReturn(false);
        when(loanRepository.countByMemberIdAndStatus(10L, LoanStatus.ACTIVE)).thenReturn(3L);

        assertThatThrownBy(() -> loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate)))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Üyenin zaten elinde bulunan aynı kitabı ikinci kez alamadığını test eder.
    @Test
    void borrowBook_rejectsSameBookAlreadyActiveForMember() {
        LocalDate borrowDate = LocalDate.of(2026, 3, 1);
        when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(2));
        when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(true));
        when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanStatus.ACTIVE, borrowDate))
                .thenReturn(false);
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(10L, 1L, LoanStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("zaten ödünç aldınız");
    }

    // Test: Stok 0 iken ödünç verilmesinin engellendiğini test eder.
    @Test
    void borrowBook_rejectsWhenStockIsZero() {
        LocalDate borrowDate = LocalDate.of(2026, 3, 1);
        when(bookService.findEntityOrThrow(1L)).thenReturn(sampleBook(0));
        when(memberService.findEntityOrThrow(10L)).thenReturn(sampleMember(true));
        when(loanRepository.existsByMemberIdAndStatusAndDueDateBefore(10L, LoanStatus.ACTIVE, borrowDate))
                .thenReturn(false);
        when(loanRepository.countByMemberIdAndStatus(10L, LoanStatus.ACTIVE)).thenReturn(0L);

        assertThatThrownBy(() -> loanService.borrowBook(new BorrowRequest(1L, 10L, borrowDate)))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: İade alındığında stoğun 1 arttığını ve gecikme cezasının hesaplandığını test eder.
    @Test
    void returnBook_restoresStockAndCalculatesLateFine() {
        Book book = sampleBook(1);
        Member member = sampleMember(true);
        Loan loan = new Loan(book, member, LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15));
        loan.setId(50L);

        when(loanRepository.findById(50L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponse res = loanService.returnBook(50L, new ReturnRequest(LocalDate.of(2026, 3, 19)));

        assertThat(res.status()).isEqualTo(LoanStatus.RETURNED);
        assertThat(res.fineAmount()).isEqualTo(20);
        assertThat(book.getAvailableCopies()).isEqualTo(2);
        verify(bookRepository).save(book);
    }

    // Test: İade edilmiş bir kaydın tekrar iade edilemediğini test eder.
    @Test
    void returnBook_rejectsAlreadyReturnedLoan() {
        Loan loan = new Loan(sampleBook(2), sampleMember(true), LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15));
        loan.setId(51L);
        loan.setStatus(LoanStatus.RETURNED);

        when(loanRepository.findById(51L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.returnBook(51L, new ReturnRequest(LocalDate.of(2026, 3, 20))))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Olmayan ödünç ID'si sorulduğunda hata fırlatıldığını test eder.
    @Test
    void getLoanById_throwsWhenNotFound() {
        when(loanRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.getLoanById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
