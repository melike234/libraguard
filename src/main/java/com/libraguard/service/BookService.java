package com.libraguard.service;

import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Book;
import com.libraguard.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

@Service
@Transactional(readOnly = true)
public class BookService {

    private static final Pattern ISBN_PATTERN = Pattern.compile("^(\\d{10}|\\d{13})$");

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> listBooks(String keyword, String category) {
        String trimmedKeyword = trimToNull(keyword);
        String trimmedCategory = trimToNull(category);
        return bookRepository.findMatchingBooks(trimmedKeyword, trimmedCategory)
                .stream()
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        return BookResponse.from(findEntityOrThrow(id));
    }

    public Book findEntityOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitap bulunamadı: id=" + id));
    }

    @Transactional
    public BookResponse createBook(BookRequest request) {
        String normalizedTitle = request.title().trim();
        String normalizedIsbn = normalizeAndValidateIsbn(request.isbn());
        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateResourceException("Bu ISBN ile kayıtlı bir kitap zaten var: " + normalizedIsbn);
        }
        if (bookRepository.existsByTitleIgnoreCase(normalizedTitle)) {
            throw new DuplicateResourceException("Bu isimde bir kitap zaten kayıtlı: " + normalizedTitle);
        }

        int totalCopies = request.totalCopies();
        int availableCopies = request.availableCopies() != null ? request.availableCopies() : totalCopies;
        validateCopyCounts(totalCopies, availableCopies);

        Book book = new Book(
                normalizedTitle,
                request.author().trim(),
                normalizedIsbn,
                request.category().trim(),
                totalCopies,
                availableCopies,
                trimToNull(request.description()),
                trimToNull(request.quote())
        );

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book existing = findEntityOrThrow(id);
        String normalizedTitle = request.title().trim();
        String normalizedIsbn = normalizeAndValidateIsbn(request.isbn());

        if (bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new DuplicateResourceException("Bu ISBN başka bir kitapta kullanılıyor: " + normalizedIsbn);
        }
        if (bookRepository.existsByTitleIgnoreCaseAndIdNot(normalizedTitle, id)) {
            throw new DuplicateResourceException("Bu isimde başka bir kitap zaten kayıtlı: " + normalizedTitle);
        }

        int borrowedCopies = existing.getTotalCopies() - existing.getAvailableCopies();
        int newTotal = request.totalCopies();
        int newAvailable = request.availableCopies() != null
                ? request.availableCopies()
                : newTotal - borrowedCopies;

        if (newTotal < borrowedCopies) {
            throw new BusinessRuleException(
                    "Toplam kopya sayısı ödünçteki kopya sayısından (" + borrowedCopies + ") az olamaz"
            );
        }
        validateCopyCounts(newTotal, newAvailable);

        existing.setTitle(normalizedTitle);
        existing.setAuthor(request.author().trim());
        existing.setIsbn(normalizedIsbn);
        existing.setCategory(request.category().trim());
        existing.setTotalCopies(newTotal);
        existing.setAvailableCopies(newAvailable);
        if (request.description() != null) {
            existing.setDescription(trimToNull(request.description()));
        }
        if (request.quote() != null) {
            existing.setQuote(trimToNull(request.quote()));
        }

        return BookResponse.from(bookRepository.save(existing));
    }

    @Transactional
    public BookResponse restockBook(Long id, int addCopies) {
        if (addCopies < 1 || addCopies > 50) {
            throw new BusinessRuleException("Eklenecek kopya sayısı 1 ile 50 arasında olmalıdır");
        }
        Book existing = findEntityOrThrow(id);
        existing.setTotalCopies(existing.getTotalCopies() + addCopies);
        existing.setAvailableCopies(existing.getAvailableCopies() + addCopies);
        return BookResponse.from(bookRepository.save(existing));
    }

    @Transactional
    public void deleteBook(Long id) {
        Book existing = findEntityOrThrow(id);
        if (existing.getAvailableCopies() < existing.getTotalCopies()) {
            throw new BusinessRuleException("Ödünçte kopyası bulunan kitap silinemez");
        }
        bookRepository.delete(existing);
    }

    public String normalizeAndValidateIsbn(String rawIsbn) {
        if (rawIsbn == null) {
            throw new BusinessRuleException("ISBN zorunludur");
        }
        String cleaned = rawIsbn.replaceAll("[\\s-]+", "");
        if (!ISBN_PATTERN.matcher(cleaned).matches()) {
            throw new BusinessRuleException("ISBN 10 veya 13 haneli rakamlardan oluşmalıdır");
        }
        return cleaned;
    }

    private void validateCopyCounts(int totalCopies, int availableCopies) {
        if (totalCopies < 1) {
            throw new BusinessRuleException("Toplam kopya sayısı en az 1 olmalıdır");
        }
        if (availableCopies < 0 || availableCopies > totalCopies) {
            throw new BusinessRuleException("Müsait kopya sayısı 0 ile toplam kopya sayısı arasında olmalıdır");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
