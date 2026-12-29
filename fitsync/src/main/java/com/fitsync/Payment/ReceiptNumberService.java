
package com.fitsync.Payment;

import com.fitsync.Gym.Gym;
import com.fitsync.Gym.GymRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiptNumberService {

    private final GymReceiptSequenceRepository sequenceRepository;
    private final GymRepository gymRepository;

    public ReceiptNumberService(
            GymReceiptSequenceRepository sequenceRepository,
            GymRepository gymRepository) {

        this.sequenceRepository = sequenceRepository;
        this.gymRepository = gymRepository;
    }

    @Transactional
    public String generateReceiptNumber(Long gymId) {

        // 1. Find Gym
        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() ->
                        new RuntimeException("Gym not found"));

        // 2. Get saved receipt prefix
        String prefix = gym.getReceiptPrefix();

        if (prefix == null || prefix.isBlank()) {
            throw new IllegalStateException(
                    "Receipt prefix is not configured for this gym"
            );
        }

        // 3. Find sequence with database lock
        GymReceiptSequence sequence =
                sequenceRepository.findByGymIdForUpdate(gymId)
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Receipt sequence not found for gym: " + gymId
                                ));

        // 4. Increment sequence
        Long nextNumber = sequence.getLastReceiptNumber() + 1;

        sequence.setLastReceiptNumber(nextNumber);

        sequenceRepository.save(sequence);

        // 5. Generate receipt number
        return prefix + String.format("%05d", nextNumber);
    }
}
