package com.libraguard.dto;

import java.time.LocalDate;

public record ReturnRequest(
        LocalDate returnDate
) {
}
