package com.fitsync.MembershipPlan;

import com.fitsync.common.enums.MembershipPlanStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MembershipPlanRepository
        extends JpaRepository<MembershipPlan, Long> {

    List<MembershipPlan> findByGymId(Long gymId);

    List<MembershipPlan> findByGymIdAndStatus(
            Long gymId,
            MembershipPlanStatus status
    );

    Optional<MembershipPlan> findByIdAndGymId(
            Long planId,
            Long gymId
    );

    boolean existsByGymIdAndPlanName(
            Long gymId,
            String planName
    );
}
