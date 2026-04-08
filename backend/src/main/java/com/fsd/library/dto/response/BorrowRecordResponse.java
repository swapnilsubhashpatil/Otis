package com.fsd.library.dto.response;

import com.fsd.library.entity.enums.BorrowStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class BorrowRecordResponse {

    private Long id;
    private Long bookId;
    private String bookTitle;
    private LocalDateTime borrowedAt;
    private LocalDate dueDate;
    private LocalDateTime returnedAt;
    private BorrowStatus status;
}
