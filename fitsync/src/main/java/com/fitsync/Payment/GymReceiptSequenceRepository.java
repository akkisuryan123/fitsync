
package com.fitsync.Payment;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface GymReceiptSequenceRepository
        extends JpaRepository<GymReceiptSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM GymReceiptSequence s
        WHERE s.gym.id = :gymId
    """)
    Optional<GymReceiptSequence> findByGymIdForUpdate(
            @Param("gymId") Long gymId
    );
}
