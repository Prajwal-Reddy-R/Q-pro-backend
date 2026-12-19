
package com.queuewise.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics")
@Getter
@Setter
@NoArgsConstructor
public class AnalyticsRecord {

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
    private Integer tokensIssued = 0;

    @Column(name = "tokens_completed", nullable = false)
    private Integer tokensCompleted = 0;

    @Column(name = "tokens_no_show", nullable = false)
    private Integer tokensNoShow = 0;

    @Column(name = "tokens_abandoned", nullable = false)
    private Integer tokensAbandoned = 0;

    @Column(name = "avg_wait_minutes", nullable = false, precision = 6, scale = 2)
    private BigDecimal avgWaitMinutes = BigDecimal.ZERO;

    @Column(name = "avg_service_minutes", nullable = false, precision = 6, scale = 2)
    private BigDecimal avgServiceMinutes = BigDecimal.ZERO;

    @Column(name = "queue_health_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal queueHealthScore = new BigDecimal("100.00");

    @Column(name = "jains_fairness_score", nullable = false, precision = 5, scale = 4)
    private BigDecimal jainsFairnessScore = BigDecimal.ONE;

    @Column(name = "counter_utilization_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal counterUtilizationPct = BigDecimal.ZERO;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
