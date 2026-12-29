package com.fitsync.MembershipPlan;
import com.fitsync.common.enums.MembershipPlanStatus;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class MembershipPlanResponseDto {

    private Long id;
    private Long gymId;
    private String planName;
    private BigDecimal price;
    private Integer durationInDays;
    private String description;
    private MembershipPlanStatus status;
}
