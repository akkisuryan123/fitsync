package com.fitsync.Member;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findByOrganizationId(Long organizationId);

    Optional<Member> findByIdAndOrganizationId(
            Long memberId,
            Long organizationId
    );

    boolean existsByOrganizationIdAndMemberCode(
            Long organizationId,
            String memberCode
    );
}