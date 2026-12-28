package com.fitsync.Member;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;


    @PostMapping("/organization/{organizationId}")
    public ResponseEntity<MemberResponseDto> createMember(
            @PathVariable Long organizationId,
            @Valid @RequestBody MemberRequestDto requestDto) {

        MemberResponseDto response =
                memberService.createMember(organizationId, requestDto);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }


    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<List<MemberResponseDto>> getMembers(
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(
                memberService.getMembersByOrganization(organizationId)
        );
    }


    @GetMapping("/{memberId}/organization/{organizationId}")
    public ResponseEntity<MemberResponseDto> getMemberById(
            @PathVariable Long memberId,
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(
                memberService.getMemberById(memberId, organizationId)
        );
    }
    // Update Member
    @PutMapping("/{memberId}/organization/{organizationId}")
    public ResponseEntity<MemberResponseDto> updateMember(
            @PathVariable Long memberId,
            @PathVariable Long organizationId,
            @Valid @RequestBody MemberRequestDto requestDto) {

        return ResponseEntity.ok(
                memberService.updateMember(
                        memberId, organizationId, requestDto)
        );
    }

    // Deactivate Member
    @PatchMapping("/{memberId}/organization/{organizationId}/deactivate")
    public ResponseEntity<MemberResponseDto> deactivateMember(
            @PathVariable Long memberId,
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(
                memberService.deactivateMember(memberId, organizationId)
        );
    }
}