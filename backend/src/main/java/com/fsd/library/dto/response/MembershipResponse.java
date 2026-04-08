package com.fsd.library.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Builder
public class MembershipResponse {

    private Long id;
    private String planName;
    private BigDecimal planPrice;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;
}
