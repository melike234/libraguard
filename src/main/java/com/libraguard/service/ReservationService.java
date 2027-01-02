package com.libraguard.service;

import com.libraguard.dto.ReservationResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Book;
import com.libraguard.model.LoanStatus;
import com.libraguard.model.Member;
import com.libraguard.model.Reservation;
import com.libraguard.model.ReservationStatus;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final LoanRepository loanRepository;
    private final BookService bookService;
    private final MemberService memberService;

    public ReservationService(
            ReservationRepository reservationRepository,
            LoanRepository loanRepository,
            BookService bookService,
            MemberService memberService
    ) {
        this.reservationRepository = reservationRepository;
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public List<ReservationResponse> listReservations(ReservationStatus status) {
        return reservationRepository.findMatchingReservations(status)
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public List<ReservationResponse> listByMemberEmail(String email) {
        return reservationRepository.findByMemberEmailWithDetails(email)
                .stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @Transactional
    public ReservationResponse reserveBook(Long bookId, Long memberId) {
        return reserveBook(bookId, memberId, null);
    }

    @Transactional
    public ReservationResponse reserveBook(Long bookId, Long memberId, LocalDate targetDate) {
        Book book = bookService.findEntityOrThrow(bookId);
        Member member = memberService.findEntityOrThrow(memberId);

        if (!member.isActive()) {
            throw new BusinessRuleException("Pasif durumdaki üye kitap rezervasyonu yapamaz");
        }
        if (loanRepository.existsByMemberIdAndBookIdAndStatus(memberId, bookId, LoanStatus.ACTIVE)) {
            throw new BusinessRuleException("Bu kitap zaten üzerinizde; rezervasyon yapamazsınız");
        }
        LocalDate effectiveDate = targetDate != null ? targetDate : LocalDate.now();
        if (effectiveDate.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("Rezervasyon tarihi bugünden önce olamaz");
        }
        if (reservationRepository.existsByBookIdAndMemberIdAndStatus(bookId, memberId, ReservationStatus.WAITING)) {
            throw new DuplicateResourceException("Bu kitap için zaten bekleyen bir rezervasyonunuz var");
        }

        Reservation saved = reservationRepository.save(new Reservation(book, member, effectiveDate));
        return ReservationResponse.from(saved);
    }

    @Transactional
    public ReservationResponse cancelReservation(Long reservationId, String requesterEmail, boolean isStaff) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Rezervasyon bulunamadı: id=" + reservationId));

        if (!isStaff && !reservation.getMember().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new BusinessRuleException("Yalnızca kendi rezervasyonunuzu iptal edebilirsiniz");
        }
        if (reservation.getStatus() != ReservationStatus.WAITING) {
            throw new BusinessRuleException("Yalnızca bekleyen rezervasyonlar iptal edilebilir");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public void completeWaitingReservationIfPresent(Long bookId, Long memberId) {
        reservationRepository.findMatchingReservations(ReservationStatus.WAITING).stream()
                .filter(r -> r.getBook().getId().equals(bookId) && r.getMember().getId().equals(memberId))
                .forEach(r -> {
                    r.setStatus(ReservationStatus.COMPLETED);
                    reservationRepository.save(r);
                });
    }
}
