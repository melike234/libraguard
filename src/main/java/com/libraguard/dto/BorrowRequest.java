package com.libraguard.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BorrowRequest(
        @NotNull(message = "Kitap ID zorunludur")
        Long bookId,

        @NotNull(message = "Üye ID zorunludur")
        Long memberId,

        LocalDate borrowDate
) {
}
