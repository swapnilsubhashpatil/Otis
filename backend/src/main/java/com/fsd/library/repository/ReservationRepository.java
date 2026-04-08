package com.fsd.library.repository;

import com.fsd.library.entity.Reservation;
import com.fsd.library.entity.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUserIdOrderByReservedAtDesc(Long userId);

    long countByUserIdAndStatus(Long userId, ReservationStatus status);
}
