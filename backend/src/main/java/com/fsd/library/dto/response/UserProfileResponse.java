package com.fsd.library.dto.response;

import com.fsd.library.entity.enums.AccountStatus;
import com.fsd.library.entity.enums.MemberType;
import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class UserProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private MemberType memberType;
    private AccountStatus status;
    private Set<String> roles;
    private Set<String> interests;
}
