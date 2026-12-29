package com.fitsync.Member;

import com.fitsync.common.enums.MembershipStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class MembershipResponseDto {

    private Long id;

    private Long memberId;
    private String memberName;

    private Long gymId;
    private String gymName;

    private Long membershipPlanId;
    private String planName;

    private LocalDate startDate;
    private LocalDate endDate;

    private MembershipStatus status;

    private LocalDateTime createdAt;
}