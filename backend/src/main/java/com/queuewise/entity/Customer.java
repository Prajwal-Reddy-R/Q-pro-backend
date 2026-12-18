package com.queuewise.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "customers")
@AllArgsConstructor
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "phone", nullable = false, length = 24)
    private String phone;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", length = 150)
    private String email;

    @Column(name = "default_priority_tier", nullable = false, length = 24)
    private String defaultPriorityTier;

    @Column(name = "push_endpoint", length = 500)
    private String pushEndpoint;

    @Column(name = "push_p256dh", length = 255)
    private String pushP256dh;

    @Column(name = "push_auth", length = 255)
    private String pushAuth;

    @Column(name = "total_visits", nullable = false)
    private Integer totalVisits;

    @Column(name = "no_show_count", nullable = false)
    private Integer noShowCount;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    // Compatibility aliases for JSON payloads using customerName / phoneNumber
    @JsonProperty("customerName")
    public String getCustomerName() {
        return fullName;
    }

    @JsonProperty("customerName")
    public void setCustomerName(String customerName) {
        if (customerName != null && (this.fullName == null || this.fullName.isBlank())) {
            this.fullName = customerName;
        }
    }

    @JsonProperty("phoneNumber")
    public String getPhoneNumber() {
        return phone;
    }

    @JsonProperty("phoneNumber")
    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber != null && (this.phone == null || this.phone.isBlank())) {
            this.phone = phoneNumber;
        }
    }

    @PrePersist
    public void setDefaults() {
        if (tenantId == null) tenantId = 1L;
        if (defaultPriorityTier == null || defaultPriorityTier.isBlank()) defaultPriorityTier = "REGULAR";
        if (totalVisits == null) totalVisits = 0;
        if (noShowCount == null) noShowCount = 0;
    }
}
