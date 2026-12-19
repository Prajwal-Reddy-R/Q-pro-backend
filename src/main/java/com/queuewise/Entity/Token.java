package com.queuewise.Entity;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "tokens")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Token {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "counter_id")
    private Long counterId;

    @Column(name = "token_number", nullable = false, length = 24)
    private String tokenNumber;

    @Column(name = "recovery_pin", nullable = false, length = 6)
    private String recoveryPin;

    @Column(name = "source", nullable = false, length = 24)
    private String source;

    @Column(name = "client_sync_id", length = 64)
    private String clientSyncId;

    @Column(name = "status", nullable = false, length = 24)
    private String status;

    @Column(name = "priority_tier", nullable = false, length = 24)
    private String priorityTier;

    @Column(name = "priority_verified", nullable = false)
    private Boolean priorityVerified;

    @Column(name = "effective_priority_score", nullable = false)
    private Integer effectivePriorityScore;

    @Column(name = "is_roam_locked", nullable = false)
    private Boolean isRoamLocked;

    @Column(name = "roam_until")
    private LocalDateTime roamUntil;

    @Column(name = "snooze_count", nullable = false)
    private Integer snoozeCount;

    @Column(name = "recovery_count", nullable = false)
    private Integer recoveryCount;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private LocalDateTime issuedAt;

    @Column(name = "arrived_at")
    private LocalDateTime arrivedAt;

    @Column(name = "called_at")
    private LocalDateTime calledAt;

    @Column(name = "service_started_at")
    private LocalDateTime serviceStartedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "grace_expires_at")
    private LocalDateTime graceExpiresAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @PrePersist
    public void setDefaults() {
        if (issuedAt == null) {
            issuedAt = LocalDateTime.now();
        }

        if (priorityTier == null) {
            priorityTier = "REGULAR";
        }

        if (priorityVerified == null) {
            priorityVerified = false;
        }

        if (effectivePriorityScore == null) {
            effectivePriorityScore = 10;
        }

        if (isRoamLocked == null) {
            isRoamLocked = false;
        }

        if (snoozeCount == null) {
            snoozeCount = 0;
        }

        if (recoveryCount == null) {
            recoveryCount = 0;
        }
    }
}
