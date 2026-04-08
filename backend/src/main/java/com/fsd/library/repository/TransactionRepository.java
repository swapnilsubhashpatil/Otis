package com.fsd.library.repository;

import com.fsd.library.entity.Transaction;
import com.fsd.library.entity.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Transaction> findByUserIdAndStatus(Long userId, TransactionStatus status);
}
