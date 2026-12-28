package com.fitsync.Member;

import com.fitsync.common.enums.MemberStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class MemberResponseDto {

    private Long id;
    private Long organizationId;
    private String memberCode;
    private String fullName;
    private String email;
    private String phone;
    private MemberStatus status;
    private LocalDateTime createdAt;
}