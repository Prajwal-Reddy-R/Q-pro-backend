package com.queuewise.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "service_sequences",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_service_sequence",
                        columnNames = {
                                "tenant_id",
                                "branch_id",
                                "service_id",
                                "sequence_date"
                        }
                )
        }
)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "branch_id", nullable = false)
    private Long branchId;

    @Column(name = "service_id", nullable = false)
    private Long serviceId;

    @Column(name = "sequence_date", nullable = false)
    private LocalDate sequenceDate;

    @Column(name = "last_number", nullable = false)
    private Integer lastNumber;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
