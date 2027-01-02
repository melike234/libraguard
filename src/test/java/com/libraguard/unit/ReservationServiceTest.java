package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.dto.ReservationResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.model.Book;
import com.libraguard.model.LoanStatus;
import com.libraguard.model.Member;
import com.libraguard.model.Reservation;
import com.libraguard.model.ReservationStatus;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookService bookService;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private ReservationService reservationService;

    private Book book(int available) {
        Book b = new Book("1984", "George Orwell", "9789750718533", "Roman", 1, available);
        b.setId(1L);
        return b;
    }

    private Member member(boolean active) {
        Member m = new Member("Mehmet Kaya", "mehmet@test.local", active);
        m.setId(2L);
        return m;
    }

    // Test: Stok 0 olan kitap için bekleyen (WAITING) rezervasyon oluşturulduğunu test eder.
    @Test
    void reserveBook_createsWaitingReservationWhenOutOfStock() {
        when(bookService.findEntityOrThrow(1L)).thenReturn(book(0));
        when(memberService.findEntityOrThrow(2L)).thenReturn(member(true));
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatus.ACTIVE)).thenReturn(false);
        when(reservationRepository.existsByBookIdAndMemberIdAndStatus(1L, 2L, ReservationStatus.WAITING)).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(10L);
            return r;
        });

        ReservationResponse res = reservationService.reserveBook(1L, 2L);
        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.status()).isEqualTo(ReservationStatus.WAITING);
    }

    // Test: Stoktan bağımsız olarak ileri bir tarihe rezervasyon oluşturulabildiğini test eder.
    @Test
    void reserveBook_allowsReservationWithTargetDateEvenWhenInStock() {
        java.time.LocalDate futureDate = java.time.LocalDate.now().plusDays(5);
        when(bookService.findEntityOrThrow(1L)).thenReturn(book(3));
        when(memberService.findEntityOrThrow(2L)).thenReturn(member(true));
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatus.ACTIVE)).thenReturn(false);
        when(reservationRepository.existsByBookIdAndMemberIdAndStatus(1L, 2L, ReservationStatus.WAITING)).thenReturn(false);
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(inv -> {
            Reservation r = inv.getArgument(0);
            r.setId(11L);
            return r;
        });

        ReservationResponse res = reservationService.reserveBook(1L, 2L, futureDate);
        assertThat(res.id()).isEqualTo(11L);
        assertThat(res.targetDate()).isEqualTo(futureDate);
        assertThat(res.status()).isEqualTo(ReservationStatus.WAITING);
    }

    // Test: Geçmiş bir tarihe rezervasyon yapılamadığını test eder.
    @Test
    void reserveBook_rejectsPastTargetDate() {
        when(bookService.findEntityOrThrow(1L)).thenReturn(book(2));
        when(memberService.findEntityOrThrow(2L)).thenReturn(member(true));
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatus.ACTIVE)).thenReturn(false);

        assertThatThrownBy(() -> reservationService.reserveBook(1L, 2L, java.time.LocalDate.now().minusDays(1)))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Zaten üyenin elindeki kitap için rezervasyon yapılamadığını test eder.
    @Test
    void reserveBook_rejectsWhenAlreadyBorrowedBySameMember() {
        when(bookService.findEntityOrThrow(1L)).thenReturn(book(0));
        when(memberService.findEntityOrThrow(2L)).thenReturn(member(true));
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatus.ACTIVE)).thenReturn(true);

        assertThatThrownBy(() -> reservationService.reserveBook(1L, 2L))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Aynı kitap için çift rezervasyon yapılamadığını test eder.
    @Test
    void reserveBook_rejectsDuplicateWaitingReservation() {
        when(bookService.findEntityOrThrow(1L)).thenReturn(book(0));
        when(memberService.findEntityOrThrow(2L)).thenReturn(member(true));
        when(loanRepository.existsByMemberIdAndBookIdAndStatus(2L, 1L, LoanStatus.ACTIVE)).thenReturn(false);
        when(reservationRepository.existsByBookIdAndMemberIdAndStatus(1L, 2L, ReservationStatus.WAITING)).thenReturn(true);

        assertThatThrownBy(() -> reservationService.reserveBook(1L, 2L))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Bir üyenin başka üyenin rezervasyonunu iptal edemediğini test eder.
    @Test
    void cancelReservation_blocksCancellingAnotherMembersReservation() {
        Reservation existing = new Reservation(book(0), member(true));
        existing.setId(9L);
        when(reservationRepository.findById(9L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> reservationService.cancelReservation(9L, "baskasi@test.local", false))
                .isInstanceOf(BusinessRuleException.class);
    }
}
