package com.queuewise.Entity;
import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "counters")
@AllArgsConstructor
@NoArgsConstructor
public class Counter {

    @Id
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "service_id")
    private Long serviceId;

    @Column(name = "assigned_staff_id")
    private Long assignedStaffId;

    @Column(name = "counter_label")
    private String counterLabel;

    // Store the database ENUM value as a String for now.
    @Column(name = "status")
    private String status;

    @Column(name = "is_wheelchair_accessible")
    private Boolean isWheelchairAccessible;

    @Column(name = "is_express_lane")
    private Boolean isExpressLane;

    @Column(name = "cognitive_load_pct")
    private Integer cognitiveLoadPct;
}

