package com.fsd.library.service;

import com.fsd.library.dto.response.BookResponse;
import com.fsd.library.dto.response.BorrowRecordResponse;
import com.fsd.library.dto.response.ReservationResponse;
import com.fsd.library.entity.Book;
import com.fsd.library.entity.BorrowRecord;
import com.fsd.library.entity.Reservation;
import com.fsd.library.entity.User;
import com.fsd.library.entity.enums.BorrowStatus;
import com.fsd.library.entity.enums.ReservationStatus;
import com.fsd.library.entity.enums.TransactionType;
import com.fsd.library.exception.AppException;
import com.fsd.library.repository.BookRepository;
import com.fsd.library.repository.BorrowRecordRepository;
import com.fsd.library.repository.ReservationRepository;
import com.fsd.library.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final ReservationRepository reservationRepository;
    private final MembershipService membershipService;
    private final TransactionService transactionService;
    private final AuthUtil authUtil;

    @Value("${app.borrow.default-days}")
    private int defaultBorrowDays;

    @Value("${app.fine.per-day}")
    private int finePerDay;

    @Value("${app.reservation.expiry-days}")
    private int reservationExpiryDays;

    public List<BookResponse> listBooks() {
        return bookRepository.findAll().stream().map(this::toBookResponse).toList();
    }

    @Transactional
    public BorrowRecordResponse borrow(Long bookId) {
        User user = authUtil.getCurrentUser();
        if (!membershipService.hasActiveMembership(user)) {
            throw new AppException("Active membership required to borrow", HttpStatus.BAD_REQUEST);
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException("Book not found", HttpStatus.NOT_FOUND));

        if (book.getAvailableCopies() <= 0) {
            throw new AppException("No copies available, reserve this title", HttpStatus.BAD_REQUEST);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord();
        record.setUser(user);
        record.setBook(book);
        record.setBorrowedAt(LocalDateTime.now());
        record.setDueDate(LocalDate.now().plusDays(defaultBorrowDays));
        record.setStatus(BorrowStatus.BORROWED);

        borrowRecordRepository.save(record);
        return toBorrowResponse(record);
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long recordId) {
        User user = authUtil.getCurrentUser();
        BorrowRecord record = borrowRecordRepository.findById(recordId)
                .orElseThrow(() -> new AppException("Borrow record not found", HttpStatus.NOT_FOUND));

        if (!record.getUser().getId().equals(user.getId())) {
            throw new AppException("Cannot return another user's book", HttpStatus.FORBIDDEN);
        }

        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new AppException("Book already returned", HttpStatus.BAD_REQUEST);
        }

        record.setReturnedAt(LocalDateTime.now());
        record.setStatus(BorrowStatus.RETURNED);
        borrowRecordRepository.save(record);

        Book book = record.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        if (record.getDueDate().isBefore(LocalDate.now())) {
            long daysLate = ChronoUnit.DAYS.between(record.getDueDate(), LocalDate.now());
            BigDecimal fineAmount = BigDecimal.valueOf(daysLate * finePerDay);
            transactionService.createSystemTransaction(user, TransactionType.LATE_FINE, fineAmount,
                    "Late fine for borrow record " + record.getId());
        }

        return toBorrowResponse(record);
    }

    @Transactional
    public ReservationResponse reserve(Long bookId) {
        User user = authUtil.getCurrentUser();
        if (!membershipService.hasActiveMembership(user)) {
            throw new AppException("Active membership required to reserve", HttpStatus.BAD_REQUEST);
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new AppException("Book not found", HttpStatus.NOT_FOUND));

        if (book.getAvailableCopies() > 0) {
            throw new AppException("Book is available for direct borrow", HttpStatus.BAD_REQUEST);
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setBook(book);
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setExpiresAt(LocalDateTime.now().plusDays(reservationExpiryDays));
        reservation.setStatus(ReservationStatus.ACTIVE);

        reservationRepository.save(reservation);
        return toReservationResponse(reservation);
    }

    public List<BorrowRecordResponse> myBorrowed() {
        User user = authUtil.getCurrentUser();
        return borrowRecordRepository.findByUserIdOrderByBorrowedAtDesc(user.getId()).stream()
                .map(this::toBorrowResponse)
                .toList();
    }

    public List<ReservationResponse> myReservations() {
        User user = authUtil.getCurrentUser();
        return reservationRepository.findByUserIdOrderByReservedAtDesc(user.getId()).stream()
                .map(this::toReservationResponse)
                .toList();
    }

    private BookResponse toBookResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .isbn(book.getIsbn())
                .title(book.getTitle())
                .author(book.getAuthor())
                .publisher(book.getPublisher())
                .category(book.getCategory())
                .totalCopies(book.getTotalCopies())
                .availableCopies(book.getAvailableCopies())
                .build();
    }

    private BorrowRecordResponse toBorrowResponse(BorrowRecord record) {
        return BorrowRecordResponse.builder()
                .id(record.getId())
                .bookId(record.getBook().getId())
                .bookTitle(record.getBook().getTitle())
                .borrowedAt(record.getBorrowedAt())
                .dueDate(record.getDueDate())
                .returnedAt(record.getReturnedAt())
                .status(record.getStatus())
                .build();
    }

    private ReservationResponse toReservationResponse(Reservation reservation) {
        return ReservationResponse.builder()
                .id(reservation.getId())
                .bookId(reservation.getBook().getId())
                .bookTitle(reservation.getBook().getTitle())
                .reservedAt(reservation.getReservedAt())
                .expiresAt(reservation.getExpiresAt())
                .status(reservation.getStatus())
                .build();
    }
}
