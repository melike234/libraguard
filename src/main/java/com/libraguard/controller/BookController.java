package com.libraguard.controller;

import com.libraguard.dto.BookRequest;
import com.libraguard.dto.BookResponse;
import com.libraguard.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Books", description = "Kutuphane kitap katalog islemleri")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Kitaplari listele veya ara")
    public List<BookResponse> list(
            @RequestParam(name = "query", required = false) String query,
            @RequestParam(name = "category", required = false) String category
    ) {
        return service.listBooks(query, category);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Tek bir kitabi getir")
    public BookResponse getOne(@PathVariable Long id) {
        return service.getBookById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni kitap kaydet")
    public BookResponse add(@Valid @RequestBody BookRequest payload) {
        return service.createBook(payload);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Kitap bilgilerini guncelle")
    public BookResponse edit(@PathVariable Long id, @Valid @RequestBody BookRequest payload) {
        return service.updateBook(id, payload);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Kitap kaydini sil")
    public void remove(@PathVariable Long id) {
        service.deleteBook(id);
    }
}
