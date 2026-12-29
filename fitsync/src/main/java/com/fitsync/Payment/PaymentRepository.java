package com.fitsync.Payment;

import com.fitsync.common.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByMembershipMemberId(Long memberId);

    List<Payment> findByMembershipGymId(Long gymId);
    List<Payment> findByMembershipGymIdAndStatus(
            Long gymId,
            PaymentStatus status
    );

    Optional<Payment> findByIdAndMembershipGymId(
            Long paymentId,
            Long gymId
    );
}