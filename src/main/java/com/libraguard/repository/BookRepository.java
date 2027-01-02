package com.libraguard.repository;

import com.libraguard.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    boolean existsByIsbnAndIdNot(String isbn, Long id);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);

    @Query("""
            SELECT b FROM Book b
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR b.isbn LIKE CONCAT('%', :keyword, '%'))
              AND (:category IS NULL OR :category = ''
                   OR LOWER(b.category) = LOWER(:category))
            ORDER BY b.id DESC
            """)
    List<Book> findMatchingBooks(@Param("keyword") String keyword, @Param("category") String category);
}
