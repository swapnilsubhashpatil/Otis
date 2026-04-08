package com.fsd.library.dto.response;

import com.fsd.library.entity.enums.TransactionStatus;
import com.fsd.library.entity.enums.TransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
public class TransactionResponse {

    private Long id;
    private TransactionType transactionType;
    private BigDecimal amount;
    private String currency;
    private TransactionStatus status;
    private String referenceCode;
    private String description;
    private LocalDateTime createdAt;
}
