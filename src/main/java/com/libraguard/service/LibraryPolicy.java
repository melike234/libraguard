package com.libraguard.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class LibraryPolicy {

    public static final int MAX_ACTIVE_LOANS = 3;
    public static final int LOAN_PERIOD_DAYS = 14;
    public static final int DAILY_FINE_TL = 5;
    public static final int MAX_FINE_TL = 150;

    private LibraryPolicy() {
    }

    public static LocalDate calculateDueDate(LocalDate borrowDate) {
        return borrowDate.plusDays(LOAN_PERIOD_DAYS);
    }

    public static boolean isOverdue(LocalDate dueDate, LocalDate referenceDate) {
        return referenceDate.isAfter(dueDate);
    }

    public static int calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (!returnDate.isAfter(dueDate)) {
            return 0;
        }
        long lateDays = ChronoUnit.DAYS.between(dueDate, returnDate);
        long rawFine = lateDays * DAILY_FINE_TL;
        return (int) Math.min(rawFine, MAX_FINE_TL);
    }
}
