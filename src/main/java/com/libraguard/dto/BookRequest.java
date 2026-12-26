package com.libraguard.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank(message = "Kitap adı zorunludur")
        @Size(max = 200, message = "Kitap adı en fazla 200 karakter olabilir")
        String title,

        @NotBlank(message = "Yazar adı zorunludur")
        @Size(max = 150, message = "Yazar adı en fazla 150 karakter olabilir")
        String author,

        @NotBlank(message = "ISBN zorunludur")
        String isbn,

        @NotBlank(message = "Kategori zorunludur")
        @Size(max = 100, message = "Kategori en fazla 100 karakter olabilir")
        String category,

        @NotNull(message = "Toplam kopya sayısı zorunludur")
        @Min(value = 1, message = "Toplam kopya sayısı en az 1 olmalıdır")
        Integer totalCopies,

        @Min(value = 0, message = "Müsait kopya sayısı 0'dan küçük olamaz")
        Integer availableCopies,

        @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir")
        String description,

        @Size(max = 500, message = "Alıntı en fazla 500 karakter olabilir")
        String quote
) {
    public BookRequest(
            String title,
            String author,
            String isbn,
            String category,
            Integer totalCopies,
            Integer availableCopies
    ) {
        this(title, author, isbn, category, totalCopies, availableCopies, null, null);
    }
}
