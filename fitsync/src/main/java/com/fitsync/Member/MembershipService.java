package com.fitsync.Member;

import com.fitsync.Gym.Gym;
import com.fitsync.Gym.GymRepository;
import com.fitsync.MembershipPlan.MembershipPlan;
import com.fitsync.MembershipPlan.MembershipPlanRepository;
import com.fitsync.common.enums.MembershipStatus;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MembershipService {

    private final MembershipRepository membershipRepository;
    private final MemberRepository memberRepository;
    private final GymRepository gymRepository;
    private final MembershipPlanRepository membershipPlanRepository;

    @Transactional
    public MembershipResponseDto createMembership(
            MembershipRequestDto requestDto) {
        Member member = memberRepository
                .findById(requestDto.getMemberId())
                .orElseThrow(() ->
                        new RuntimeException("Member not found"));


        Gym gym = gymRepository
                .findById(requestDto.getGymId())
                .orElseThrow(() ->
                        new RuntimeException("Gym not found"));


        MembershipPlan plan = membershipPlanRepository
                .findByIdAndGymId(
                        requestDto.getMembershipPlanId(),
                        gym.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Membership plan not found for this gym"));


        if (!member.getOrganization().getId()
                .equals(gym.getOrganization().getId())) {

            throw new RuntimeException(
                    "Member and Gym belong to different organizations");
        }

        if (member.getStatus() !=
                com.fitsync.common.enums.MemberStatus.ACTIVE) {

            throw new RuntimeException("Member is not active");
        }


        if (plan.getStatus() !=
                com.fitsync.common.enums.MembershipPlanStatus.ACTIVE) {

            throw new RuntimeException("Membership plan is inactive");
        }


        LocalDate startDate = requestDto.getStartDate();

        if (startDate.isBefore(LocalDate.now())) {
            throw new RuntimeException(
                    "Start date cannot be in the past");
        }

        LocalDate endDate = startDate.plusDays(
                plan.getDurationInDays() - 1
        );

        Membership membership = Membership.builder()
                .member(member)
                .gym(gym)
                .membershipPlan(plan)
                .startDate(startDate)
                .endDate(endDate)
                .status(MembershipStatus.PENDING)
                .build();

        Membership savedMembership =
                membershipRepository.save(membership);

        return mapToResponse(savedMembership);
    }

    public List<MembershipResponseDto> getMemberMemberships(
            Long memberId) {

        return membershipRepository.findByMemberId(memberId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    public List<MembershipResponseDto> getGymMemberships(
            Long gymId) {

        return membershipRepository.findByGymId(gymId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MembershipResponseDto getMembershipById(
            Long membershipId,
            Long gymId) {

        Membership membership = membershipRepository
                .findByIdAndGymId(membershipId, gymId)
                .orElseThrow(() ->
                        new RuntimeException("Membership not found"));

        return mapToResponse(membership);
    }


    private MembershipResponseDto mapToResponse(
            Membership membership) {

        return MembershipResponseDto.builder()
                .id(membership.getId())

                .memberId(membership.getMember().getId())
                .memberName(membership.getMember().getFullName())

                .gymId(membership.getGym().getId())
                .gymName(membership.getGym().getGymName())

                .membershipPlanId(
                        membership.getMembershipPlan().getId())

                .planName(
                        membership.getMembershipPlan().getPlanName())

                .startDate(membership.getStartDate())
                .endDate(membership.getEndDate())

                .status(membership.getStatus())
                .createdAt(membership.getCreatedAt())
                .build();
    }
}