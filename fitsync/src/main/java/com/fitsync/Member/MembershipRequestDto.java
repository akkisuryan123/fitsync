package com.fitsync.Member;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class MembershipRequestDto {

    @NotNull(message = "Member ID is required")
    private Long memberId;

    @NotNull(message = "Gym ID is required")
    private Long gymId;

    @NotNull(message = "Membership Plan ID is required")
    private Long membershipPlanId;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;
}