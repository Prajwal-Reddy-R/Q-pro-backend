
package com.queuewise.Repository;

import com.queuewise.Entity.TokenEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TokenEventRepository extends JpaRepository<TokenEvent, Long> {

    // Queue Replay: Fetch events within the given time range
    @Query(value = """
            SELECT *
            FROM token_events
            WHERE tenant_id = :tenantId
              AND branch_id = :branchId
              AND created_at >= :startTime
              AND created_at <= :endTime
            ORDER BY created_at ASC
            """, nativeQuery = true)
    List<TokenEvent> findReplayEvents(
            @Param("tenantId") Long tenantId,
            @Param("branchId") Long branchId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Diagnostic: Count events for a tenant and branch
    @Query(value = """
            SELECT COUNT(*)
            FROM token_events
            WHERE tenant_id = :tenantId
              AND branch_id = :branchId
            """, nativeQuery = true)
    Long countReplayEvents(
            @Param("tenantId") Long tenantId,
            @Param("branchId") Long branchId
    );

    // Fetch events for a particular token
    List<TokenEvent> findByTokenIdOrderByCreatedAtAsc(Long tokenId);
}
