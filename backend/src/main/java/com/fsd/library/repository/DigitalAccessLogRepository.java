package com.fsd.library.repository;

import com.fsd.library.entity.DigitalAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DigitalAccessLogRepository extends JpaRepository<DigitalAccessLog, Long> {

    List<DigitalAccessLog> findByUserIdOrderByAccessedAtDesc(Long userId);
}
