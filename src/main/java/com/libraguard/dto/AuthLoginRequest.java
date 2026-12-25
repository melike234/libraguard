package com.libraguard.dto;

import jakarta.validation.constraints.NotBlank;

public record AuthLoginRequest(
        @NotBlank(message = "Kullanıcı adı zorunludur")
        String username,

        @NotBlank(message = "Şifre zorunludur")
        String password
) {
}
