
package com.queuewise.Repository;

import com.queuewise.Entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    // Customer token history
    List<Token> findByCustomerId(Long customerId);

    List<Token> findByCustomerIdOrderByIssuedAtDesc(Long customerId);

    List<Token> findByIdAndCustomerId(Long id, Long customerId);

    // Fetch all branch tokens for a time period
    List<Token> findByTenantIdAndBranchIdAndIssuedAtBetweenOrderByIssuedAtAsc(
            Long tenantId,
            Long branchId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    // Fetch tokens for a particular service
    List<Token> findByTenantIdAndBranchIdAndServiceIdAndIssuedAtBetweenOrderByIssuedAtAsc(
            Long tenantId,
            Long branchId,
            Long serviceId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    // Token status analytics
    long countByTenantIdAndBranchIdAndIssuedAtBetweenAndStatus(
            Long tenantId,
            Long branchId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String status
    );

    // Discover tenant, branch and service combinations
    // for analytics rollup
    interface AnalyticsScope {
        Long getTenantId();

        Long getBranchId();

        Long getServiceId();
    }

    @Query("""
            SELECT DISTINCT
                t.tenantId AS tenantId,
                t.branchId AS branchId,
                t.serviceId AS serviceId
            FROM Token t
            WHERE t.issuedAt BETWEEN :startTime AND :endTime
            """)
    List<AnalyticsScope> findAnalyticsScopes(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Check database used by Spring Boot
    @Query(value = "SELECT DATABASE()", nativeQuery = true)
    String findCurrentDatabase();
}
