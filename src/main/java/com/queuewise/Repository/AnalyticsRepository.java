
package com.queuewise.Repository;

import com.queuewise.Entity.AnalyticsRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AnalyticsRepository
        extends JpaRepository<AnalyticsRecord, Long> {

    // Fetch analytics records for dashboard
    List<AnalyticsRecord>
    findByTenantIdAndBranchIdAndBucketDateBetweenOrderByBucketDateAscBucketHourAsc(
            Long tenantId,
            Long branchId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Find records for a particular date and granularity
    List<AnalyticsRecord>
    findAllByTenantIdAndBranchIdAndBucketDateAndGranularity(
            Long tenantId,
            Long branchId,
            LocalDate bucketDate,
            String granularity
    );

    // Find an existing hourly or daily record
    Optional<AnalyticsRecord>
    findFirstByTenantIdAndBranchIdAndServiceIdAndBucketDateAndBucketHourAndGranularity(
            Long tenantId,
            Long branchId,
            Long serviceId,
            LocalDate bucketDate,
            Integer bucketHour,
            String granularity
    );
}
