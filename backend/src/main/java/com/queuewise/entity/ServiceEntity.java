package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "services")
@AllArgsConstructor
@NoArgsConstructor
public class ServiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "code", nullable = false, length = 24)
    private String serviceCode;

    @Column(name = "name", nullable = false, length = 100)
    private String serviceName;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "avg_service_minutes", nullable = false)
    private Integer avgServiceMins;

    @Column(name = "required_docs", length = 500)
    private String requiredDocs;

    @Column(name = "optional_docs", length = 500)
    private String optionalDocs;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (branchId == null) branchId = 1L;
        if (avgServiceMins == null) avgServiceMins = 10;
        if (isActive == null) isActive = true;
    }
}
