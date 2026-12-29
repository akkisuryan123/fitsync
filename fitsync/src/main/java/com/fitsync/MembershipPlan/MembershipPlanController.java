package com.fitsync.MembershipPlan;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/membership-plans")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public MembershipPlanController(
            MembershipPlanService membershipPlanService) {

        this.membershipPlanService = membershipPlanService;
    }

    @PostMapping("/gym/{gymId}")
    public ResponseEntity<MembershipPlanResponseDto> createPlan(
            @PathVariable Long gymId,
            @Valid @RequestBody MembershipPlanRequestDto requestDto) {

        MembershipPlanResponseDto response =
                membershipPlanService.createPlan(gymId, requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/gym/{gymId}")
    public ResponseEntity<List<MembershipPlanResponseDto>> getPlansByGym(
            @PathVariable Long gymId) {

        return ResponseEntity.ok(
                membershipPlanService.getPlansByGym(gymId)
        );
    }

    @GetMapping("/{planId}/gym/{gymId}")
    public ResponseEntity<MembershipPlanResponseDto> getPlanById(
            @PathVariable Long planId,
            @PathVariable Long gymId) {

        return ResponseEntity.ok(
                membershipPlanService.getPlanById(planId, gymId)
        );
    }

    @PutMapping("/{planId}/gym/{gymId}")
    public ResponseEntity<MembershipPlanResponseDto> updatePlan(
            @PathVariable Long planId,
            @PathVariable Long gymId,
            @Valid @RequestBody MembershipPlanRequestDto requestDto) {

        return ResponseEntity.ok(
                membershipPlanService.updatePlan(
                        planId, gymId, requestDto
                )
        );
    }

    @PatchMapping("/{planId}/gym/{gymId}/deactivate")
    public ResponseEntity<String> deactivatePlan(
            @PathVariable Long planId,
            @PathVariable Long gymId) {

        membershipPlanService.deactivatePlan(planId, gymId);

        return ResponseEntity.ok(
                "Membership plan deactivated successfully"
        );
    }


}
