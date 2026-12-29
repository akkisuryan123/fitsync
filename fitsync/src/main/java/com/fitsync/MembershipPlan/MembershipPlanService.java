package com.fitsync.MembershipPlan;

import com.fitsync.Gym.Gym;
import com.fitsync.Gym.GymRepository;
import com.fitsync.common.enums.MembershipPlanStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;
    private final GymRepository gymRepository;

    public MembershipPlanService(
            MembershipPlanRepository membershipPlanRepository,
            GymRepository gymRepository) {

        this.membershipPlanRepository = membershipPlanRepository;
        this.gymRepository = gymRepository;
    }

    @Transactional
    public MembershipPlanResponseDto createPlan(
            Long gymId,
            MembershipPlanRequestDto requestDto) {

        // 1. Find Gym
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Gym not found"
                ));

        // 2. Check duplicate plan name
        String planName = requestDto.getPlanName().trim();

        if (membershipPlanRepository.existsByGymIdAndPlanName(
                gymId, planName)) {

            throw new IllegalArgumentException(
                    "Membership plan already exists in this gym"
            );
        }

        // 3. Create Membership Plan
        MembershipPlan plan = new MembershipPlan();

        plan.setGym(gym);
        plan.setPlanName(planName);
        plan.setPrice(requestDto.getPrice());
        plan.setDurationInDays(requestDto.getDurationInDays());
        plan.setDescription(requestDto.getDescription());

        MembershipPlan savedPlan =
                membershipPlanRepository.save(plan);

        // 4. Return Response DTO
        return MembershipPlanResponseDto.builder()
                .id(savedPlan.getId())
                .gymId(gym.getId())
                .planName(savedPlan.getPlanName())
                .price(savedPlan.getPrice())
                .durationInDays(savedPlan.getDurationInDays())
                .description(savedPlan.getDescription())
                .status(savedPlan.getStatus())
                .build();
    }

    public List<MembershipPlanResponseDto> getPlansByGym(Long gymId) {

        return membershipPlanRepository.findByGymId(gymId)
                .stream()
                .map(plan -> MembershipPlanResponseDto.builder()
                        .id(plan.getId())
                        .gymId(plan.getGym().getId())
                        .planName(plan.getPlanName())
                        .price(plan.getPrice())
                        .durationInDays(plan.getDurationInDays())
                        .description(plan.getDescription())
                        .status(plan.getStatus())
                        .build())
                .toList();
    }

    public MembershipPlanResponseDto getPlanById(
            Long planId,
            Long gymId) {

        MembershipPlan plan = membershipPlanRepository
                .findByIdAndGymId(planId, gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership plan not found in this gym"
                ));

        return MembershipPlanResponseDto.builder()
                .id(plan.getId())
                .gymId(plan.getGym().getId())
                .planName(plan.getPlanName())
                .price(plan.getPrice())
                .durationInDays(plan.getDurationInDays())
                .description(plan.getDescription())
                .status(plan.getStatus())
                .build();
    }

    @Transactional
    public MembershipPlanResponseDto updatePlan(
            Long planId,
            Long gymId,
            MembershipPlanRequestDto requestDto) {

        MembershipPlan plan = membershipPlanRepository
                .findByIdAndGymId(planId, gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership plan not found in this gym"
                ));

        String planName = requestDto.getPlanName().trim();

        boolean duplicateName =
                membershipPlanRepository.existsByGymIdAndPlanName(
                        gymId, planName
                );

        if (duplicateName &&
                !plan.getPlanName().equalsIgnoreCase(planName)) {

            throw new IllegalArgumentException(
                    "Membership plan name already exists"
            );
        }

        plan.setPlanName(planName);
        plan.setPrice(requestDto.getPrice());
        plan.setDurationInDays(requestDto.getDurationInDays());
        plan.setDescription(requestDto.getDescription());

        MembershipPlan updatedPlan =
                membershipPlanRepository.save(plan);

        return MembershipPlanResponseDto.builder()
                .id(updatedPlan.getId())
                .gymId(gymId)
                .planName(updatedPlan.getPlanName())
                .price(updatedPlan.getPrice())
                .durationInDays(updatedPlan.getDurationInDays())
                .description(updatedPlan.getDescription())
                .status(updatedPlan.getStatus())
                .build();
    }

    @Transactional
    public void deactivatePlan(Long planId, Long gymId) {

        MembershipPlan plan = membershipPlanRepository
                .findByIdAndGymId(planId, gymId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Membership plan not found in this gym"
                ));

        plan.setStatus(MembershipPlanStatus.INACTIVE);

        membershipPlanRepository.save(plan);
    }


}
