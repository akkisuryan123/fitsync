package com.fitsync.organization.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserResponseDto {

    private Long id;
    private String fullName;
    private String email;
    private String username;
    private String phone;
    private boolean emailVerified;
    private boolean enabled;
}
