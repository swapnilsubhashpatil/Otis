package com.fsd.library.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DigitalAccessLogResponse {

    private Long id;
    private Long resourceId;
    private String resourceTitle;
    private LocalDateTime accessedAt;
    private Integer sessionDurationSec;
    private String deviceType;
}
