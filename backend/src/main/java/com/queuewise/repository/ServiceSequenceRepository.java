package com.queuewise.repository;

import com.queuewise.entity.ServiceSequence;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface ServiceSequenceRepository extends JpaRepository<ServiceSequence, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM ServiceSequence s
        WHERE s.tenantId = :tenantId
        AND s.branchId = :branchId
        AND s.serviceId = :serviceId
        AND s.sequenceDate = :sequenceDate
        """)
    Optional<ServiceSequence> findSequenceForUpdate(
            @Param("tenantId") Long tenantId,
            @Param("branchId") Long branchId,
            @Param("serviceId") Long serviceId,
            @Param("sequenceDate") LocalDate sequenceDate
    );

    @Modifying
    @Query(value = """
        INSERT INTO service_sequences
        (tenant_id, branch_id, service_id, sequence_date, last_number)
        VALUES
        (:tenantId, :branchId, :serviceId, :sequenceDate, 0)
        ON DUPLICATE KEY UPDATE id = id
        """, nativeQuery = true)
    void initializeSequence(
            @Param("tenantId") Long tenantId,
            @Param("branchId") Long branchId,
            @Param("serviceId") Long serviceId,
            @Param("sequenceDate") LocalDate sequenceDate
    );
}
