package com.libraguard.unit;

import com.libraguard.service.*;

import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.exception.BusinessRuleException;
import com.libraguard.exception.DuplicateResourceException;
import com.libraguard.exception.ResourceNotFoundException;
import com.libraguard.model.Book;
import com.libraguard.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    // Test: Tireli 13 haneli ISBN'in temizlenip müsait kopyanın varsayılan atandığını test eder.
    @Test
    void createBook_normalizesHyphenatedIsbn13AndDefaultsAvailableCopies() {
        BookRequest req = new BookRequest(
                "Yazilim Test Rehberi",
                "Ayse Demir",
                "978-605-123-456-7",
                "Bilgisayar",
                4,
                null
        );

        when(bookRepository.existsByIsbn("9786051234567")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        BookResponse res = bookService.createBook(req);

        assertThat(res.id()).isEqualTo(10L);
        assertThat(res.isbn()).isEqualTo("9786051234567");
        assertThat(res.totalCopies()).isEqualTo(4);
        assertThat(res.availableCopies()).isEqualTo(4);
    }

    // Test: 10 haneli geçerli ISBN'in kabul edildiğini test eder.
    @Test
    void createBook_acceptsTenDigitIsbn() {
        BookRequest req = new BookRequest("Algoritma Notlari", "Mehmet Kaya", "1234567890", "Bilgisayar", 2, 2);

        when(bookRepository.existsByIsbn("1234567890")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse res = bookService.createBook(req);
        assertThat(res.isbn()).isEqualTo("1234567890");
    }

    // Test: Harf içeren veya yanlış uzunluktaki ISBN'in reddedildiğini test eder.
    @Test
    void createBook_rejectsInvalidIsbnLengthOrLetters() {
        BookRequest shortIsbn = new BookRequest("Deneme", "Yazar", "12345", "Roman", 1, 1);
        BookRequest alphaIsbn = new BookRequest("Deneme", "Yazar", "123456789X", "Roman", 1, 1);

        assertThatThrownBy(() -> bookService.createBook(shortIsbn))
                .isInstanceOf(BusinessRuleException.class);
        assertThatThrownBy(() -> bookService.createBook(alphaIsbn))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Aynı ISBN ile ikinci kitabın eklenemediğini test eder.
    @Test
    void createBook_rejectsDuplicateIsbn() {
        BookRequest req = new BookRequest("Veri Tabani", "Can Yilmaz", "9780000000001", "Muhendislik", 3, 3);
        when(bookRepository.existsByIsbn("9780000000001")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    // Test: Aynı isimle ikinci kitabın eklenemediğini test eder.
    @Test
    void createBook_rejectsDuplicateTitle() {
        BookRequest req = new BookRequest("  Dune  ", "Frank Herbert", "9780000000099", "Bilim Kurgu", 2, 2);
        when(bookRepository.existsByIsbn("9780000000099")).thenReturn(false);
        when(bookRepository.existsByTitleIgnoreCase("Dune")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(req))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Dune");
    }

    // Test: Müsait kopya sayısının toplam kopyadan büyük olamadığını test eder.
    @Test
    void createBook_rejectsAvailableGreaterThanTotal() {
        BookRequest req = new BookRequest("Veri Tabani", "Can Yilmaz", "9780000000002", "Muhendislik", 2, 5);
        when(bookRepository.existsByIsbn("9780000000002")).thenReturn(false);

        assertThatThrownBy(() -> bookService.createBook(req))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Olmayan kitap ID'si sorulduğunda hata fırlatıldığını test eder.
    @Test
    void getBookById_throwsWhenNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // Test: Toplam kopyanın ödünçteki kopya sayısının altına düşürülemediğini test eder.
    @Test
    void updateBook_rejectsTotalBelowBorrowedCount() {
        Book existing = new Book("Eski Baslik", "Yazar", "9780000000003", "Tarih", 5, 2);
        existing.setId(3L); // 3 kopya oduncte

        BookRequest update = new BookRequest("Yeni Baslik", "Yazar", "9780000000003", "Tarih", 2, null);
        when(bookRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(bookRepository.existsByIsbnAndIdNot("9780000000003", 3L)).thenReturn(false);

        assertThatThrownBy(() -> bookService.updateBook(3L, update))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Ödünçte kopyası bulunan kitabın silinemediğini test eder.
    @Test
    void deleteBook_rejectsWhenCopiesAreBorrowed() {
        Book borrowedBook = new Book("Oduncte Kitap", "Yazar", "9780000000004", "Bilim", 3, 1);
        borrowedBook.setId(4L);

        when(bookRepository.findById(4L)).thenReturn(Optional.of(borrowedBook));

        assertThatThrownBy(() -> bookService.deleteBook(4L))
                .isInstanceOf(BusinessRuleException.class);
    }

    // Test: Tüm kopyaları rafta olan kitabın silinebildiğini test eder.
    @Test
    void deleteBook_deletesWhenAllCopiesAvailable() {
        Book freeBook = new Book("Musait Kitap", "Yazar", "9780000000005", "Bilim", 3, 3);
        freeBook.setId(5L);

        when(bookRepository.findById(5L)).thenReturn(Optional.of(freeBook));

        bookService.deleteBook(5L);

        verify(bookRepository).delete(freeBook);
    }
}
