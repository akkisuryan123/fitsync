package com.fitsync.Member;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memberships")
@RequiredArgsConstructor
public class MembershipController {

    private final MembershipService membershipService;
    @PostMapping
    public ResponseEntity<MembershipResponseDto> createMembership(
            @Valid @RequestBody MembershipRequestDto requestDto) {

        return new ResponseEntity<>(
                membershipService.createMembership(requestDto),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/member/{memberId}")
    public ResponseEntity<List<MembershipResponseDto>>
    getMemberMemberships(@PathVariable Long memberId) {

        return ResponseEntity.ok(
                membershipService.getMemberMemberships(memberId)
        );
    }

    @GetMapping("/gym/{gymId}")
    public ResponseEntity<List<MembershipResponseDto>>
    getGymMemberships(@PathVariable Long gymId) {

        return ResponseEntity.ok(
                membershipService.getGymMemberships(gymId)
        );
    }

    @GetMapping("/{membershipId}/gym/{gymId}")
    public ResponseEntity<MembershipResponseDto> getMembershipById(
            @PathVariable Long membershipId,
            @PathVariable Long gymId) {

        return ResponseEntity.ok(
                membershipService.getMembershipById(
                        membershipId, gymId)
        );
    }
}