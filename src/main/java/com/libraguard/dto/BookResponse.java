package com.libraguard.dto;

import com.libraguard.model.Book;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        String category,
        Integer totalCopies,
        Integer availableCopies,
        String description,
        String quote,
        Integer favoriteCount
) {
    public BookResponse(
            Long id,
            String title,
            String author,
            String isbn,
            String category,
            Integer totalCopies,
            Integer availableCopies,
            String description,
            String quote
    ) {
        this(id, title, author, isbn, category, totalCopies, availableCopies, description, quote, 0);
    }

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getDescription(),
                book.getQuote(),
                book.getFavoriteCount()
        );
    }
}
