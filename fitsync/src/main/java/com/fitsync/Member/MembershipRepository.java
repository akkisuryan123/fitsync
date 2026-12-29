package com.fitsync.Member;

import com.fitsync.common.enums.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository
        extends JpaRepository<Membership, Long> {

    List<Membership> findByMemberId(Long memberId);
    List<Membership> findByGymId(Long gymId);
    List<Membership> findByGymIdAndStatus(
            Long gymId,
            MembershipStatus status
    );
    Optional<Membership> findByIdAndGymId(
            Long membershipId,
            Long gymId
    );
    boolean existsByMemberIdAndGymIdAndStatus(
            Long memberId,
            Long gymId,
            MembershipStatus status
    );
}