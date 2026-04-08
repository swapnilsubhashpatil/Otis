package com.fsd.library.repository;

import com.fsd.library.entity.BorrowRecord;
import com.fsd.library.entity.enums.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByUserIdOrderByBorrowedAtDesc(Long userId);

    long countByUserIdAndStatus(Long userId, BorrowStatus status);
}
