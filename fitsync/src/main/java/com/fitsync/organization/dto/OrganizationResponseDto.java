package com.fitsync.organization.dto;

import com.fitsync.common.enums.OrganizationStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrganizationResponseDto {

    private Long id;
    private String organizationName;
    private String slug;
    private OrganizationStatus status;
}
