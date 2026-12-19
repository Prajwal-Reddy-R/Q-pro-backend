
package com.queuewise.Service.analytics;

import com.queuewise.Entity.AnalyticsRecord;
import com.queuewise.Entity.Token;
import com.queuewise.Repository.AnalyticsRepository;
import com.queuewise.Repository.TokenRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class AnalyticsAndAiRollupScheduler {

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private AnalyticsRepository analyticsRepository;

    // Runs every hour at minute 5.
    @Scheduled(cron = "0 5 * * * *", zone = "Asia/Kolkata")
    @Transactional
    public void hourlyRollup() {

        LocalDateTime endTime = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        LocalDateTime startTime = endTime.minusHours(1);

        processHourlyRollup(startTime, endTime);
    }

    // Runs daily at 12:05 AM.
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Kolkata")
    @Transactional
    public void dailyRollup() {

        LocalDate yesterday = LocalDate.now().minusDays(1);

        LocalDateTime startTime = yesterday.atStartOfDay();
        LocalDateTime endTime = yesterday.plusDays(1).atStartOfDay();

        processDailyRollup(startTime, endTime);
    }

    // Manual rollup trigger.
    @Transactional
    public String triggerRollup() {

        System.out.println("========== MANUAL ROLLUP STARTED ==========");

        System.out.println("SPRING BOOT DATABASE: "
                + tokenRepository.findCurrentDatabase());

        LocalDate today = LocalDate.now();

        LocalDateTime startTime = today.atStartOfDay();

        LocalDateTime currentHour = LocalDateTime.now()
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        System.out.println("TODAY: " + today);
        System.out.println("CURRENT HOUR: " + currentHour);

        // Process every completed hour of today.
        while (startTime.isBefore(currentHour)) {

            LocalDateTime endTime = startTime.plusHours(1);

            processHourlyRollup(startTime, endTime);

            startTime = endTime;
        }

        // Process today's daily analytics during manual testing.
        LocalDateTime dailyStartTime = today.atStartOfDay();
        LocalDateTime dailyEndTime = LocalDateTime.now();

        processDailyRollup(
                dailyStartTime,
                dailyEndTime
        );

        System.out.println("========== MANUAL ROLLUP FINISHED ==========");

        return "Hourly and daily analytics rollup completed successfully.";
    }

    // -----------------------------------------
    // HOURLY ROLLUP
    // -----------------------------------------

    private void processHourlyRollup(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        System.out.println("-----------------------------------------");
        System.out.println("ROLLUP TIME: " + startTime + " to " + endTime);

        List<TokenRepository.AnalyticsScope> scopes =
                tokenRepository.findAnalyticsScopes(
                        startTime,
                        endTime.minusNanos(1)
                );

        System.out.println("ANALYTICS SCOPES FOUND: " + scopes.size());

        for (TokenRepository.AnalyticsScope scope : scopes) {

            System.out.println("SCOPE FOUND: Tenant = "
                    + scope.getTenantId()
                    + ", Branch = " + scope.getBranchId()
                    + ", Service = " + scope.getServiceId());

            // Fetch only tokens belonging to this service.
            List<Token> serviceTokens =
                    tokenRepository
                            .findByTenantIdAndBranchIdAndServiceIdAndIssuedAtBetweenOrderByIssuedAtAsc(
                                    scope.getTenantId(),
                                    scope.getBranchId(),
                                    scope.getServiceId(),
                                    startTime,
                                    endTime.minusNanos(1)
                            );

            System.out.println("SERVICE TOKENS FOUND: "
                    + serviceTokens.size());

            if (serviceTokens.isEmpty()) {
                System.out.println("NO SERVICE TOKENS FOUND. SKIPPING THIS HOUR.");
                continue;
            }

            AnalyticsRecord record = getOrCreateRecord(
                    scope.getTenantId(),
                    scope.getBranchId(),
                    scope.getServiceId(),
                    startTime.toLocalDate(),
                    startTime.getHour(),
                    "HOURLY"
            );

            updateRecord(record, serviceTokens);

            System.out.println("SAVING ANALYTICS RECORD: "
                    + record.getTenantId() + " | "
                    + record.getBranchId() + " | "
                    + record.getServiceId() + " | "
                    + record.getBucketDate() + " | "
                    + record.getBucketHour());

            analyticsRepository.save(record);

            System.out.println("ANALYTICS RECORD SAVED SUCCESSFULLY.");
        }
    }

    // -----------------------------------------
    // DAILY ROLLUP
    // -----------------------------------------

    private void processDailyRollup(
            LocalDateTime startTime,
            LocalDateTime endTime) {

        System.out.println("DAILY ROLLUP TIME: "
                + startTime + " to " + endTime);

        if (!startTime.isBefore(endTime)) {
            System.out.println("DAILY ROLLUP SKIPPED: INVALID TIME RANGE.");
            return;
        }

        List<TokenRepository.AnalyticsScope> scopes =
                tokenRepository.findAnalyticsScopes(
                        startTime,
                        endTime.minusNanos(1)
                );

        System.out.println("DAILY ANALYTICS SCOPES FOUND: "
                + scopes.size());

        // Group tokens by tenant and branch.
        // Daily analytics are branch-level.
        Map<BranchKey, List<Token>> branchTokens =
                scopes.stream()
                        .map(scope -> new BranchKey(
                                scope.getTenantId(),
                                scope.getBranchId()
                        ))
                        .distinct()
                        .collect(Collectors.toMap(
                                key -> key,
                                key -> tokenRepository
                                        .findByTenantIdAndBranchIdAndIssuedAtBetweenOrderByIssuedAtAsc(
                                                key.tenantId(),
                                                key.branchId(),
                                                startTime,
                                                endTime.minusNanos(1)
                                        )
                        ));

        for (Map.Entry<BranchKey, List<Token>> entry
                : branchTokens.entrySet()) {

            BranchKey key = entry.getKey();
            List<Token> tokens = entry.getValue();

            if (tokens.isEmpty()) {
                continue;
            }

            AnalyticsRecord record = getOrCreateRecord(
                    key.tenantId(),
                    key.branchId(),
                    null,
                    startTime.toLocalDate(),
                    null,
                    "DAILY"
            );

            updateRecord(record, tokens);

            System.out.println("SAVING DAILY ANALYTICS RECORD: "
                    + record.getTenantId() + " | "
                    + record.getBranchId() + " | "
                    + record.getBucketDate());

            analyticsRepository.save(record);

            System.out.println("DAILY ANALYTICS RECORD SAVED SUCCESSFULLY.");
        }
    }

    // Used to identify each branch.
    private record BranchKey(Long tenantId, Long branchId) {
    }

    // -----------------------------------------
    // FIND OR CREATE RECORD
    // -----------------------------------------

    private AnalyticsRecord getOrCreateRecord(
            Long tenantId,
            Long branchId,
            Long serviceId,
            LocalDate bucketDate,
            Integer bucketHour,
            String granularity) {

        AnalyticsRecord record = analyticsRepository
                .findFirstByTenantIdAndBranchIdAndServiceIdAndBucketDateAndBucketHourAndGranularity(
                        tenantId,
                        branchId,
                        serviceId,
                        bucketDate,
                        bucketHour,
                        granularity
                )
                .orElseGet(AnalyticsRecord::new);

        record.setTenantId(tenantId);
        record.setBranchId(branchId);
        record.setServiceId(serviceId);
        record.setBucketDate(bucketDate);
        record.setBucketHour(bucketHour);
        record.setGranularity(granularity);

        return record;
    }

    // -----------------------------------------
    // UPDATE ANALYTICS RECORD
    // -----------------------------------------

    private void updateRecord(
            AnalyticsRecord record,
            List<Token> tokens) {

        int issued = tokens.size();
        int completed = countStatus(tokens, "COMPLETED");
        int noShow = countStatus(tokens, "NO_SHOW");
        int abandoned = countStatus(tokens, "CANCELLED");

        record.setTokensIssued(issued);
        record.setTokensCompleted(completed);
        record.setTokensNoShow(noShow);
        record.setTokensAbandoned(abandoned);

        record.setAvgWaitMinutes(calculateAverageWait(tokens));

        record.setAvgServiceMinutes(
                calculateAverageService(tokens)
        );

        // Temporary placeholders.
        // Replace with actual handbook formulas before reporting
        // these as calculated scores.
        record.setQueueHealthScore(
                new BigDecimal("100.00")
        );

        record.setJainsFairnessScore(
                BigDecimal.ONE
        );

        // Counter integration from Developer 2 is pending.
        record.setCounterUtilizationPct(
                BigDecimal.ZERO
        );
    }

    // -----------------------------------------
    // COUNT TOKEN STATUSES
    // -----------------------------------------

    private int countStatus(
            List<Token> tokens,
            String status) {

        return (int) tokens.stream()
                .filter(token ->
                        status.equalsIgnoreCase(token.getStatus()))
                .count();
    }

    // -----------------------------------------
    // AVERAGE WAIT TIME
    // -----------------------------------------

    private BigDecimal calculateAverageWait(
            List<Token> tokens) {

        List<Long> waitTimes = tokens.stream()
                .filter(token ->
                        token.getIssuedAt() != null
                                && token.getCalledAt() != null)
                .map(token ->
                        Duration.between(
                                token.getIssuedAt(),
                                token.getCalledAt()
                        ).toSeconds())
                .filter(seconds -> seconds >= 0)
                .toList();

        if (waitTimes.isEmpty()) {
            return BigDecimal.ZERO;
        }

        double average = waitTimes.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        return BigDecimal.valueOf(average)
                .divide(
                        BigDecimal.valueOf(60),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    // -----------------------------------------
    // AVERAGE SERVICE TIME
    // -----------------------------------------

    private BigDecimal calculateAverageService(
            List<Token> tokens) {

        List<Long> serviceTimes = tokens.stream()
                .filter(token ->
                        token.getServiceStartedAt() != null
                                && token.getCompletedAt() != null)
                .map(token ->
                        Duration.between(
                                token.getServiceStartedAt(),
                                token.getCompletedAt()
                        ).toSeconds())
                .filter(seconds -> seconds >= 0)
                .toList();

        if (serviceTimes.isEmpty()) {
            return BigDecimal.ZERO;
        }

        double average = serviceTimes.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);

        return BigDecimal.valueOf(average)
                .divide(
                        BigDecimal.valueOf(60),
                        2,
                        RoundingMode.HALF_UP
                );
    }
}
