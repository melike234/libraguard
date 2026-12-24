package com.libraguard.dto;

import com.libraguard.model.Loan;
import com.libraguard.model.LoanStatus;
import com.libraguard.service.LibraryPolicy;

import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String bookIsbn,
        Long memberId,
        String memberName,
        LocalDate borrowDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status,
        boolean overdue,
        int fineAmount
) {
    public static LoanResponse from(Loan loan, LocalDate referenceDate) {
        boolean isOverdue = loan.getStatus() == LoanStatus.ACTIVE
                && LibraryPolicy.isOverdue(loan.getDueDate(), referenceDate);
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBook().getIsbn(),
                loan.getMember().getId(),
                loan.getMember().getFullName(),
                loan.getBorrowDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus(),
                isOverdue,
                loan.getFineAmount()
        );
    }
}
