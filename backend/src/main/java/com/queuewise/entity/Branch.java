package com.queuewise.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(name = "branches")
public class Branch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    @JsonIgnore
    private Tenant tenant;

    @Transient
    private Long tenantId;

    public Long getTenantId() {
        return tenantId != null ? tenantId : (tenant != null ? tenant.getId() : null);
    }

    @Column(nullable = false, length = 32)
    private String code;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal longitude;

    @Column(name = "geofence_radius_meters", nullable = false)
    private Integer geofenceRadiusMeters = 150;

    @Column(name = "open_time", nullable = false)
    private LocalTime openTime;

    @Column(name = "close_time", nullable = false)
    private LocalTime closeTime;

    @Column(name = "cutoff_minutes", nullable = false)
    private Integer cutoffMinutes = 30;

    @Column(name = "qr_secret", nullable = false, length = 128)
    private String qrSecret;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}
