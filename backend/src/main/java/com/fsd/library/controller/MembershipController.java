package com.fsd.library.controller;

import com.fsd.library.dto.request.SubscribeMembershipRequest;
import com.fsd.library.dto.response.ApiResponse;
import com.fsd.library.dto.response.MembershipResponse;
import com.fsd.library.entity.MembershipPlan;
import com.fsd.library.service.MembershipService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;

    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<MembershipPlan>>> plans() {
        return ResponseEntity.ok(ApiResponse.ok("Membership plans", membershipService.listPlans()));
    }

    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<MembershipResponse>> subscribe(@Valid @RequestBody SubscribeMembershipRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Membership subscribed", membershipService.subscribe(request.getPlanId())));
    }

    @PostMapping("/renew")
    public ResponseEntity<ApiResponse<MembershipResponse>> renew(@Valid @RequestBody SubscribeMembershipRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Membership renewed", membershipService.renew(request.getPlanId())));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MembershipResponse>> myMembership() {
        return ResponseEntity.ok(ApiResponse.ok("Membership details", membershipService.myMembership()));
    }
}
