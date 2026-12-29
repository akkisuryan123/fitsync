package com.fitsync.Gym;

import com.fitsync.common.enums.GymStatus;
import com.fitsync.organization.entity.Organization;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "gyms")
@Getter
@Setter
@NoArgsConstructor
public class Gym {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, length = 150)
    private String gymName;

    @Column(length = 255)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 10)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GymStatus status = GymStatus.ACTIVE;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    @Column(
            name = "receipt_prefix",
            nullable = false,
            unique = true,
            length = 10
    )
    private String receiptPrefix;

    @Column(name = "logo_url", length = 1000)
    private String logoUrl;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
