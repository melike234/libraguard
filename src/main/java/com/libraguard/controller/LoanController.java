package com.libraguard.controller;

import com.libraguard.dto.BorrowRequest;
import com.libraguard.dto.LoanResponse;
import com.libraguard.dto.ReturnRequest;
import com.libraguard.model.LoanStatus;
import com.libraguard.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans", description = "Odunc alma ve iade islemleri")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Odunc kayitlarini listele (duruma gore filtrelenebilir)")
    public List<LoanResponse> list(@RequestParam(name = "status", required = false) LoanStatus status) {
        return service.listLoans(status);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Tek bir odunc kaydini getir")
    public LoanResponse getOne(@PathVariable Long id) {
        return service.getLoanById(id);
    }

    @PostMapping("/borrow")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Kitap odunc ver")
    public LoanResponse borrow(@Valid @RequestBody BorrowRequest payload) {
        return service.borrowBook(payload);
    }

    @PostMapping("/{id}/return")
    @Operation(summary = "Kitap iade al ve gecikme cezasini hesapla")
    public LoanResponse returnLoan(
            @PathVariable Long id,
            @RequestBody(required = false) ReturnRequest payload
    ) {
        return service.returnBook(id, payload);
    }
}
