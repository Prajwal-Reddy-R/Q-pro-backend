package com.queuewise.Entity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "services")
@AllArgsConstructor
@NoArgsConstructor
public class ServiceEntity {

    @Id
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "service_code")
    private String serviceCode;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "avg_service_mins")
    private Integer avgServiceMins;

    @Column(name = "ema_service_mins")
    private Double emaServiceMins;

    @Column(name = "daily_capacity")
    private Integer dailyCapacity;

    @Column(name = "walkin_reserve_pct")
    private Integer walkinReservePct;

    @Column(name = "online_booking_enabled")
    private Boolean onlineBookingEnabled;

    @Column(name = "walkin_enabled")
    private Boolean walkinEnabled;

    @Column(name = "required_docs_json", columnDefinition = "JSON")
    private String requiredDocsJson;

    @Column(name = "optional_docs_json", columnDefinition = "JSON")
    private String optionalDocsJson;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}

