package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wait_predictions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class WaitPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "token_id", nullable = false)
    private Long tokenId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "predicted_wait_minutes", nullable = false)
    private Integer predictedWaitMinutes;

    @Column(name = "window_start_minutes", nullable = false)
    private Integer windowStartMinutes;

    @Column(name = "window_end_minutes", nullable = false)
    private Integer windowEndMinutes;

    @Column(name = "confidence_pct", nullable = false, precision = 5, scale = 2)
    private BigDecimal confidencePct;

    @Column(name = "ema_service_minutes", nullable = false, precision = 6, scale = 2)
    private BigDecimal emaServiceMinutes;

    @Column(name = "calculated_at", nullable = false, updatable = false)
    private LocalDateTime calculatedAt;
}
