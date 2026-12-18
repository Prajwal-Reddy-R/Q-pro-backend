package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "tenants")
public class Tenant extends BaseEntity {

    @Column(name = "org_code", nullable = false, unique = true, length = 32)
    private String orgCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "vip_enabled", nullable = false)
    private Boolean vipEnabled = false;

    @Column(name = "max_active_tokens", nullable = false)
    private Integer maxActiveTokens = 1;

    @Column(name = "no_show_grace_seconds", nullable = false)
    private Integer noShowGraceSeconds = 90;

    @Column(name = "priority_grace_seconds", nullable = false)
    private Integer priorityGraceSeconds = 180;

    @Column(name = "auto_dispatch_seconds", nullable = false)
    private Integer autoDispatchSeconds = 15;
}
