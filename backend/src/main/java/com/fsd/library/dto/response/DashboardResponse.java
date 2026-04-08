package com.fsd.library.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class DashboardResponse {

    private String membershipPlan;
    private String membershipExpiry;
    private long activeBorrowCount;
    private long activeReservationCount;
    private BigDecimal pendingFineAmount;
}
