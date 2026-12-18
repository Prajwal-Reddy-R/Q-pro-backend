package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "feedback")
@AllArgsConstructor
@NoArgsConstructor
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "token_id", nullable = false, unique = true)
    private Long tokenId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "counter_id")
    private Long counterId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "wait_satisfaction", nullable = false)
    private Integer waitSatisfaction;

    @Column(name = "comment", length = 500)
    private String comment;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (branchId == null) branchId = 1L;
        if (waitSatisfaction == null) waitSatisfaction = rating != null ? rating : 5;
    }
}
