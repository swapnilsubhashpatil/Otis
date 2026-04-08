package com.fsd.library.service;

import com.fsd.library.dto.request.TransactionRequest;
import com.fsd.library.dto.response.TransactionResponse;
import com.fsd.library.entity.Transaction;
import com.fsd.library.entity.User;
import com.fsd.library.entity.enums.TransactionStatus;
import com.fsd.library.entity.enums.TransactionType;
import com.fsd.library.exception.AppException;
import com.fsd.library.repository.TransactionRepository;
import com.fsd.library.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AuthUtil authUtil;

    @Transactional
    public TransactionResponse pay(TransactionRequest request) {
        User user = authUtil.getCurrentUser();
        Transaction transaction = create(user, request.getTransactionType(), request.getAmount(), request.getDescription());
        return toResponse(transaction);
    }

    @Transactional
    public Transaction createSystemTransaction(User user,
            TransactionType type,
            BigDecimal amount,
            String description) {
        return create(user, type, amount, description);
    }

    public List<TransactionResponse> myTransactions() {
        User user = authUtil.getCurrentUser();
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public TransactionResponse getMyTransaction(Long id) {
        User user = authUtil.getCurrentUser();
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new AppException("Transaction not found", HttpStatus.NOT_FOUND));

        if (!transaction.getUser().getId().equals(user.getId())) {
            throw new AppException("Not allowed", HttpStatus.FORBIDDEN);
        }

        return toResponse(transaction);
    }

    public BigDecimal pendingFineAmount(User user) {
        return transactionRepository.findByUserIdAndStatus(user.getId(), TransactionStatus.PENDING)
                .stream()
                .filter(t -> t.getTransactionType() == TransactionType.LATE_FINE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Transaction create(User user,
            TransactionType type,
            BigDecimal amount,
            String description) {
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setCurrency("INR");
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setReferenceCode("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        transaction.setDescription(description != null ? description : type.name());
        return transactionRepository.save(transaction);
    }

    private TransactionResponse toResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .transactionType(transaction.getTransactionType())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .status(transaction.getStatus())
                .referenceCode(transaction.getReferenceCode())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
