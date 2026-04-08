package com.fsd.library.repository;

import com.fsd.library.entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {

    Optional<Membership> findTopByUserIdOrderByEndDateDesc(Long userId);
}
