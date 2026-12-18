package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "notifications")
@AllArgsConstructor
@NoArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "token_id", nullable = false)
    private Long tokenId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "type", nullable = false, length = 32)
    private String type;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "delivery_channel", nullable = false, length = 24)
    private String deliveryChannel;

    @Column(name = "is_delivered", nullable = false)
    private Boolean isDelivered;

    @Column(name = "is_acknowledged", nullable = false)
    private Boolean isAcknowledged;

    @Column(name = "acknowledged_at")
    private LocalDateTime acknowledgedAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (branchId == null) branchId = 1L;
        if (deliveryChannel == null || deliveryChannel.isBlank()) deliveryChannel = "IN_APP";
        if (isDelivered == null) isDelivered = false;
        if (isAcknowledged == null) isAcknowledged = false;
    }
}
