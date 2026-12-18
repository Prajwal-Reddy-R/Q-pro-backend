package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "service_edges")
@AllArgsConstructor
@NoArgsConstructor
public class ServiceEdge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "from_service_id", nullable = false)
    private Long fromServiceId;

    @Column(name = "to_service_id", nullable = false)
    private Long toServiceId;

    @Column(name = "walk_minutes", nullable = false)
    private Integer transitionWalkMins;

    @Column(name = "is_mandatory", nullable = false)
    private Boolean isMandatory;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (branchId == null) branchId = 1L;
        if (transitionWalkMins == null) transitionWalkMins = 2;
        if (isMandatory == null) isMandatory = false;
    }
}
