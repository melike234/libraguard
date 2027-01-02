package com.libraguard.dto;

import com.libraguard.model.Reservation;
import com.libraguard.model.ReservationStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String bookAuthor,
        Long memberId,
        String memberName,
        ReservationStatus status,
        LocalDate targetDate,
        LocalDateTime createdAt
) {
    public ReservationResponse(
            Long id,
            Long bookId,
            String bookTitle,
            String bookAuthor,
            Long memberId,
            String memberName,
            ReservationStatus status,
            LocalDateTime createdAt
    ) {
        this(id, bookId, bookTitle, bookAuthor, memberId, memberName, status,
                createdAt != null ? createdAt.toLocalDate() : null, createdAt);
    }

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getBook().getId(),
                reservation.getBook().getTitle(),
                reservation.getBook().getAuthor(),
                reservation.getMember().getId(),
                reservation.getMember().getFullName(),
                reservation.getStatus(),
                reservation.getTargetDate(),
                reservation.getCreatedAt()
        );
    }
}
