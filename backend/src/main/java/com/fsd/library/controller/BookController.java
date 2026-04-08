package com.fsd.library.controller;

import com.fsd.library.dto.response.ApiResponse;
import com.fsd.library.dto.response.BookResponse;
import com.fsd.library.dto.response.BorrowRecordResponse;
import com.fsd.library.dto.response.ReservationResponse;
import com.fsd.library.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookResponse>>> listBooks() {
        return ResponseEntity.ok(ApiResponse.ok("Books list", bookService.listBooks()));
    }

    @PostMapping("/borrow/{bookId}")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> borrow(@PathVariable Long bookId) {
        return ResponseEntity.ok(ApiResponse.ok("Book borrowed", bookService.borrow(bookId)));
    }

    @PostMapping("/return/{borrowRecordId}")
    public ResponseEntity<ApiResponse<BorrowRecordResponse>> returnBook(@PathVariable Long borrowRecordId) {
        return ResponseEntity.ok(ApiResponse.ok("Book returned", bookService.returnBook(borrowRecordId)));
    }

    @PostMapping("/reserve/{bookId}")
    public ResponseEntity<ApiResponse<ReservationResponse>> reserve(@PathVariable Long bookId) {
        return ResponseEntity.ok(ApiResponse.ok("Book reserved", bookService.reserve(bookId)));
    }

    @GetMapping("/my/borrowed")
    public ResponseEntity<ApiResponse<List<BorrowRecordResponse>>> myBorrowed() {
        return ResponseEntity.ok(ApiResponse.ok("Borrow history", bookService.myBorrowed()));
    }

    @GetMapping("/my/reservations")
    public ResponseEntity<ApiResponse<List<ReservationResponse>>> myReservations() {
        return ResponseEntity.ok(ApiResponse.ok("Reservation history", bookService.myReservations()));
    }
}
