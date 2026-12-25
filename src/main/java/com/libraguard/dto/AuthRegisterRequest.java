package com.libraguard.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthRegisterRequest(
        @NotBlank(message = "Kullanıcı adı zorunludur")
        @Size(min = 3, max = 60, message = "Kullanıcı adı 3 ile 60 karakter arasında olmalıdır")
        String username,

        @NotBlank(message = "Ad soyad zorunludur")
        @Size(max = 150, message = "Ad soyad en fazla 150 karakter olabilir")
        String fullName,

        @NotBlank(message = "E-posta zorunludur")
        @Email(message = "Geçerli bir e-posta adresi giriniz")
        @Size(max = 150, message = "E-posta en fazla 150 karakter olabilir")
        String email,

        @NotBlank(message = "Şifre zorunludur")
        @Size(min = 6, max = 100, message = "Şifre en az 6 karakter olmalıdır")
        String password
) {
}
