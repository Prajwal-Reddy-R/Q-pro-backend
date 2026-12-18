package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "analytics")
@AllArgsConstructor
@NoArgsConstructor
public class Analytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "bucket_date", nullable = false)
    private LocalDate bucketDate;

    @Column(name = "bucket_hour")
    private Integer bucketHour;

    @Column(name = "granularity", nullable = false, length = 16)
    private String granularity;

    @Column(name = "tokens_issued", nullable = false)
    private Integer tokensIssued;

    @Column(name = "tokens_completed", nullable = false)
    private Integer tokensCompleted;

    @Column(name = "tokens_no_show", nullable = false)
    private Integer tokensNoShow;

    @Column(name = "tokens_abandoned", nullable = false)
    private Integer tokensAbandoned;

    @Column(name = "avg_wait_minutes", nullable = false, precision = 6, scale = 2)
    private BigDecimal avgWaitMinutes;

    @Column(name = "avg_service_minutes", nullable = false, precision = 6, scale = 2)
    private BigDecimal avgServiceMinutes;

    @Column(name = "queue_health_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal queueHealthScore;

    @Column(name = "jains_fairness_score", nullable = false, precision = 5, scale = 4)
    private BigDecimal jainsFairnessScore;

    @Column(name = "counter_utilization_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal counterUtilizationPct;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (branchId == null) branchId = 1L;
        if (bucketDate == null) bucketDate = LocalDate.now();
        if (granularity == null || granularity.isBlank()) granularity = "DAILY";
        if (tokensIssued == null) tokensIssued = 0;
        if (tokensCompleted == null) tokensCompleted = 0;
        if (tokensNoShow == null) tokensNoShow = 0;
        if (tokensAbandoned == null) tokensAbandoned = 0;
        if (avgWaitMinutes == null) avgWaitMinutes = BigDecimal.ZERO;
        if (avgServiceMinutes == null) avgServiceMinutes = BigDecimal.ZERO;
        if (queueHealthScore == null) queueHealthScore = BigDecimal.valueOf(100.00);
        if (jainsFairnessScore == null) jainsFairnessScore = BigDecimal.ONE;
        if (counterUtilizationPct == null) counterUtilizationPct = BigDecimal.ZERO;
    }
}
