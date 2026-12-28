package com.fitsync.Member;


import com.fitsync.Member.MemberRepository;
import com.fitsync.common.enums.MemberStatus;
import com.fitsync.organization.entity.Organization;
import com.fitsync.organization.repository.OrganizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final OrganizationRepository organizationRepository;
    private String generateMemberCode(Long organizationId) {

     String memberCode;

        do {
            memberCode = "FS-" + organizationId + "-"
                    + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (memberRepository
                .existsByOrganizationIdAndMemberCode(
                        organizationId, memberCode));

        return memberCode;
    }
    @Transactional
    public MemberResponseDto createMember(
            Long organizationId,
            MemberRequestDto requestDto) {

        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Organization not found"));

        Member member = Member.builder()
                .organization(organization)
                .memberCode(generateMemberCode(organizationId))
                .fullName(requestDto.getFullName())
                .email(requestDto.getEmail())
                .phone(requestDto.getPhone())
                .status(MemberStatus.ACTIVE)
                .build();

        Member savedMember = memberRepository.save(member);

        return mapToResponse(savedMember);
    }

    public List<MemberResponseDto> getMembersByOrganization(
            Long organizationId) {

        if (!organizationRepository.existsById(organizationId)) {
            throw new RuntimeException("Organization not found");
        }

        return memberRepository.findByOrganizationId(organizationId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public MemberResponseDto getMemberById(
            Long memberId,
            Long organizationId) {

        Member member = memberRepository
                .findByIdAndOrganizationId(memberId, organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Member not found"));

        return mapToResponse(member);
    }



    private MemberResponseDto mapToResponse(Member member) {

        return MemberResponseDto.builder()
                .id(member.getId())
                .organizationId(member.getOrganization().getId())
                .memberCode(member.getMemberCode())
                .fullName(member.getFullName())
                .email(member.getEmail())
                .phone(member.getPhone())
                .status(member.getStatus())
                .createdAt(member.getCreatedAt())
                .build();
    }
    @Transactional
    public MemberResponseDto updateMember(
            Long memberId,
            Long organizationId,
            MemberRequestDto requestDto) {

        Member member = memberRepository
                .findByIdAndOrganizationId(memberId, organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Member not found"));

        member.setFullName(requestDto.getFullName());
        member.setEmail(requestDto.getEmail());
        member.setPhone(requestDto.getPhone());

        Member updatedMember = memberRepository.save(member);

        return mapToResponse(updatedMember);
    }

    @Transactional
    public MemberResponseDto deactivateMember(
            Long memberId,
            Long organizationId) {

        Member member = memberRepository
                .findByIdAndOrganizationId(memberId, organizationId)
                .orElseThrow(() ->
                        new RuntimeException("Member not found"));

        member.setStatus(MemberStatus.INACTIVE);

        Member updatedMember = memberRepository.save(member);

        return mapToResponse(updatedMember);
    }
}