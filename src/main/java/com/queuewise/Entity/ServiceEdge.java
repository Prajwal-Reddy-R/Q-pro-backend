package com.queuewise.Entity;
import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Table(name = "service_edges")
@AllArgsConstructor
@NoArgsConstructor
public class ServiceEdge {

    @Id
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "from_service_id")
    private Long fromServiceId;

    @Column(name = "to_service_id")
    private Long toServiceId;

    @Column(name = "transition_walk_mins")
    private Integer transitionWalkMins;

    @Column(name = "is_mandatory")
    private Boolean isMandatory;
}

