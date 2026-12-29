
package com.fitsync.Payment;

import com.fitsync.Gym.Gym;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(
        name = "gym_receipt_sequences",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "gym_id")
        }
)
@Getter
@Setter
public class GymReceiptSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gym_id", nullable = false, unique = true)
    private Gym gym;

    @Column(nullable = false)
    private Long lastReceiptNumber = 0L;
}
