package com.fsd.library.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubscribeMembershipRequest {

    @NotNull
    private Long planId;
}
