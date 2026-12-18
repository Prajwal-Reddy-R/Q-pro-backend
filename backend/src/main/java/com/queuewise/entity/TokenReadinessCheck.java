package com.queuewise.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "token_readiness_checks")
@AllArgsConstructor
@NoArgsConstructor
public class TokenReadinessCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "token_id", nullable = false)
    private Long tokenId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "document_name", nullable = false, length = 120)
    private String documentName;

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired;

    @Column(name = "is_verified", nullable = false)
    private Boolean isVerified;

    @Column(name = "verified_by_user_id")
    private Long verifiedByUserId;

    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    @Column(name = "remarks", length = 255)
    private String remarks;

    @JsonProperty("readinessStatus")
    public String getReadinessStatus() {
        return Boolean.TRUE.equals(isVerified) ? "VERIFIED" : "PENDING";
    }

    @JsonProperty("guidanceText")
    public String getGuidanceText() {
        return remarks != null ? remarks : (documentName != null ? "Required: " + documentName : "");
    }

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (isRequired == null) isRequired = true;
        if (isVerified == null) isVerified = false;
    }
}
