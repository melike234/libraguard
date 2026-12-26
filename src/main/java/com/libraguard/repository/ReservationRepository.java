package com.libraguard.repository;

import com.libraguard.model.Reservation;
import com.libraguard.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByBookIdAndMemberIdAndStatus(Long bookId, Long memberId, ReservationStatus status);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.book
            JOIN FETCH r.member
            WHERE (:status IS NULL OR r.status = :status)
            ORDER BY r.createdAt DESC
            """)
    List<Reservation> findMatchingReservations(@Param("status") ReservationStatus status);

    @Query("""
            SELECT r FROM Reservation r
            JOIN FETCH r.book
            JOIN FETCH r.member
            WHERE LOWER(r.member.email) = LOWER(:email)
            ORDER BY r.createdAt DESC
            """)
    List<Reservation> findByMemberEmailWithDetails(@Param("email") String email);
}
