package com.fitsync.Gym;

import com.fitsync.common.enums.GymStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GymRepository extends JpaRepository<Gym, Long> {

    List<Gym> findByOrganizationId(Long organizationId);

    List<Gym> findByOrganizationIdAndStatus(
            Long organizationId,
            GymStatus status
    );

    Optional<Gym> findByIdAndOrganizationId(
            Long gymId,
            Long organizationId
    );

    boolean existsByOrganizationIdAndGymName(
            Long organizationId,
            String gymName
    );
    boolean existsByReceiptPrefix(String receiptPrefix);
}
