package com.fsd.library.service;

import com.fsd.library.dto.response.MembershipResponse;
import com.fsd.library.entity.Membership;
import com.fsd.library.entity.MembershipPlan;
import com.fsd.library.entity.User;
import com.fsd.library.exception.AppException;
import com.fsd.library.repository.MembershipPlanRepository;
import com.fsd.library.repository.MembershipRepository;
import com.fsd.library.util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final MembershipRepository membershipRepository;
    private final AuthUtil authUtil;

    public List<MembershipPlan> listPlans() {
        return membershipPlanRepository.findAll();
    }

    @Transactional
    public MembershipResponse subscribe(Long planId) {
        User user = authUtil.getCurrentUser();
        MembershipPlan plan = membershipPlanRepository.findById(planId)
                .orElseThrow(() -> new AppException("Plan not found", HttpStatus.NOT_FOUND));

        membershipRepository.findTopByUserIdOrderByEndDateDesc(user.getId()).ifPresent(existing -> {
            existing.setActive(false);
            membershipRepository.save(existing);
        });

        LocalDate start = LocalDate.now();
        Membership membership = new Membership();
        membership.setUser(user);
        membership.setPlan(plan);
        membership.setStartDate(start);
        membership.setEndDate(start.plusDays(plan.getDurationDays()));
        membership.setActive(true);

        membershipRepository.save(membership);

        return toResponse(membership);
    }

    @Transactional
    public MembershipResponse renew(Long planId) {
        return subscribe(planId);
    }

    public MembershipResponse myMembership() {
        User user = authUtil.getCurrentUser();
        Membership membership = membershipRepository.findTopByUserIdOrderByEndDateDesc(user.getId())
                .orElseThrow(() -> new AppException("No membership found", HttpStatus.NOT_FOUND));
        return toResponse(membership);
    }

    public boolean hasActiveMembership(User user) {
        return membershipRepository.findTopByUserIdOrderByEndDateDesc(user.getId())
                .map(membership -> membership.isActive() && !membership.getEndDate().isBefore(LocalDate.now()))
                .orElse(false);
    }

    private MembershipResponse toResponse(Membership membership) {
        return MembershipResponse.builder()
                .id(membership.getId())
                .planName(membership.getPlan().getName())
                .planPrice(membership.getPlan().getPrice())
                .startDate(membership.getStartDate())
                .endDate(membership.getEndDate())
                .active(membership.isActive())
                .build();
    }
}
