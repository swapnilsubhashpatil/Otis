package com.fsd.library.service;

import com.fsd.library.dto.response.DashboardResponse;
import com.fsd.library.entity.Membership;
import com.fsd.library.entity.User;
import com.fsd.library.entity.enums.BorrowStatus;
import com.fsd.library.entity.enums.ReservationStatus;
import com.fsd.library.repository.BorrowRecordRepository;
import com.fsd.library.repository.MembershipRepository;
import com.fsd.library.repository.ReservationRepository;
import com.fsd.library.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final AuthUtil authUtil;
    private final MembershipRepository membershipRepository;
    private final BorrowRecordRepository borrowRecordRepository;
    private final ReservationRepository reservationRepository;
    private final TransactionService transactionService;

    public DashboardResponse getDashboard() {
        User user = authUtil.getCurrentUser();

        Membership membership = membershipRepository.findTopByUserIdOrderByEndDateDesc(user.getId()).orElse(null);
        long borrowCount = borrowRecordRepository.countByUserIdAndStatus(user.getId(), BorrowStatus.BORROWED);
        long reservationCount = reservationRepository.countByUserIdAndStatus(user.getId(), ReservationStatus.ACTIVE);
        BigDecimal pendingFine = transactionService.pendingFineAmount(user);

        return DashboardResponse.builder()
                .membershipPlan(membership != null ? membership.getPlan().getName() : "Not subscribed")
                .membershipExpiry(membership != null ? membership.getEndDate().toString() : "N/A")
                .activeBorrowCount(borrowCount)
                .activeReservationCount(reservationCount)
                .pendingFineAmount(pendingFine)
                .build();
    }
}
