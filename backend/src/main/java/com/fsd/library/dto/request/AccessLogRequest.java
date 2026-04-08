package com.fsd.library.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccessLogRequest {

    private Integer sessionDurationSec;
    private String deviceType;
}
