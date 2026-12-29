package com.fitsync.Gym;

import com.fitsync.common.enums.GymStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class GymResponseDto {

    private Long id;
    private Long organizationId;
    private String gymName;
    private String address;
    private String city;
    private String phone;
    private GymStatus status;
    private String receiptPrefix;
}
