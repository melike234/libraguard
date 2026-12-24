package com.libraguard.repository;

import com.libraguard.model.Loan;
import com.libraguard.model.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByMemberIdAndStatus(Long memberId, LoanStatus status);

    boolean existsByMemberIdAndStatusAndDueDateBefore(Long memberId, LoanStatus status, LocalDate date);

    @Query("""
            SELECT l FROM Loan l
            JOIN FETCH l.book
            JOIN FETCH l.member
            WHERE (:status IS NULL OR l.status = :status)
            ORDER BY l.id DESC
            """)
    List<Loan> findMatchingLoans(@Param("status") LoanStatus status);
}
