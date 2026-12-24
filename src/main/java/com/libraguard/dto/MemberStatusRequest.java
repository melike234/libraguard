package com.libraguard.dto;

import jakarta.validation.constraints.NotNull;

public record MemberStatusRequest(
        @NotNull(message = "Aktiflik durumu zorunludur")
        Boolean active
) {
}
