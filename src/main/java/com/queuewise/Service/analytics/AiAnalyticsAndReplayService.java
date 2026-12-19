
package com.queuewise.Service.analytics;

import com.queuewise.Entity.AnalyticsRecord;
import com.queuewise.Entity.TokenEvent;

import com.queuewise.Repository.AnalyticsRepository;
import com.queuewise.Repository.TokenEventRepository;

import com.queuewise.dto.analytics.AnalyticsDashboardResponse;
import com.queuewise.dto.analytics.AiInsightItem;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiAnalyticsAndReplayService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    @Autowired
    private TokenEventRepository tokenEventRepository;

    @Autowired
    private AnalyticsAndAiRollupScheduler rollupScheduler;

    // -----------------------------------------
    // 1. ANALYTICS DASHBOARD
    // -----------------------------------------

    public AnalyticsDashboardResponse getDashboardMetrics(
            Long tenantId,
            Long branchId) {

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        List<AnalyticsRecord> records =
                analyticsRepository
                        .findByTenantIdAndBranchIdAndBucketDateBetweenOrderByBucketDateAscBucketHourAsc(
                                tenantId, branchId, startDate, endDate);

        List<AnalyticsRecord> hourlyRecords = records.stream()
                .filter(record ->
                        "HOURLY".equalsIgnoreCase(record.getGranularity()))
                .toList();

        int totalIssued = hourlyRecords.stream()
                .mapToInt(record -> safeInt(record.getTokensIssued()))
                .sum();

        int totalNoShow = hourlyRecords.stream()
                .mapToInt(record -> safeInt(record.getTokensNoShow()))
                .sum();

        int totalAbandoned = hourlyRecords.stream()
                .mapToInt(record -> safeInt(record.getTokensAbandoned()))
                .sum();

        BigDecimal abandonmentRate =
                calculatePercentage(totalAbandoned, totalIssued);

        BigDecimal noShowRate =
                calculatePercentage(totalNoShow, totalIssued);

        BigDecimal averageWait =
                averageMetric(hourlyRecords, AnalyticsRecord::getAvgWaitMinutes);

        BigDecimal averageService =
                averageMetric(hourlyRecords, AnalyticsRecord::getAvgServiceMinutes);

        BigDecimal queueHealth =
                averageMetric(hourlyRecords, AnalyticsRecord::getQueueHealthScore);

        BigDecimal fairness =
                averageMetric(hourlyRecords, AnalyticsRecord::getJainsFairnessScore);

        BigDecimal counterUtilization =
                averageMetric(hourlyRecords, AnalyticsRecord::getCounterUtilizationPct);

        // Heatmap
        Map<String, Integer> heatmapMap = new HashMap<>();

        for (AnalyticsRecord record : hourlyRecords) {
            if (record.getBucketHour() == null) {
                continue;
            }

            int dayOfWeek = record.getBucketDate()
                    .getDayOfWeek().getValue();

            int hour = record.getBucketHour();

            String key = dayOfWeek + "-" + hour;

            heatmapMap.merge(
                    key,
                    safeInt(record.getTokensIssued()),
                    Integer::sum
            );
        }

        List<AnalyticsDashboardResponse.HeatmapItem> heatmap =
                new ArrayList<>();

        for (Map.Entry<String, Integer> entry : heatmapMap.entrySet()) {
            String[] parts = entry.getKey().split("-");

            heatmap.add(
                    new AnalyticsDashboardResponse.HeatmapItem(
                            Integer.parseInt(parts[0]),
                            Integer.parseInt(parts[1]),
                            entry.getValue()
                    )
            );
        }

        heatmap.sort(
                Comparator.comparing(
                        AnalyticsDashboardResponse.HeatmapItem::dayOfWeek
                ).thenComparing(
                        AnalyticsDashboardResponse.HeatmapItem::hour
                )
        );

        // Peak hours
        Map<Integer, Integer> peakHourMap = new HashMap<>();

        for (AnalyticsRecord record : hourlyRecords) {
            if (record.getBucketHour() == null) {
                continue;
            }

            peakHourMap.merge(
                    record.getBucketHour(),
                    safeInt(record.getTokensIssued()),
                    Integer::sum
            );
        }

        List<AnalyticsDashboardResponse.PeakHourItem> peakHours =
                peakHourMap.entrySet()
                        .stream()
                        .map(entry ->
                                new AnalyticsDashboardResponse.PeakHourItem(
                                        entry.getKey(),
                                        entry.getValue()
                                )
                        )
                        .sorted(
                                Comparator.comparing(
                                        AnalyticsDashboardResponse.PeakHourItem::tokenCount
                                ).reversed()
                        )
                        .toList();

        return new AnalyticsDashboardResponse(
                queueHealth,
                fairness,
                abandonmentRate,
                noShowRate,
                averageWait,
                averageService,
                counterUtilization,
                heatmap,
                peakHours
        );
    }

    // -----------------------------------------
    // 2. QUEUE REPLAY
    // -----------------------------------------

    public List<TokenEvent> getQueueReplay(
            Long tenantId,
            Long branchId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (tenantId == null || branchId == null) {
            throw new IllegalArgumentException(
                    "Tenant ID and Branch ID are required"
            );
        }

        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required"
            );
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException(
                    "Start time must be before end time"
            );
        }

        Duration duration = Duration.between(startTime, endTime);

        if (duration.compareTo(Duration.ofHours(24)) > 0) {
            throw new IllegalArgumentException(
                    "Queue replay supports a maximum of 24 hours"
            );
        }

        return tokenEventRepository.findReplayEvents(
                tenantId,
                branchId,
                startTime,
                endTime
        );
    }

    // -----------------------------------------
    // 3. AI QUEUE INSIGHTS
    // -----------------------------------------

    public List<AiInsightItem> getAiInsights(
            Long tenantId,
            Long branchId) {

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(6);

        List<AnalyticsRecord> records =
                analyticsRepository
                        .findByTenantIdAndBranchIdAndBucketDateBetweenOrderByBucketDateAscBucketHourAsc(
                                tenantId, branchId, startDate, endDate);

        List<AnalyticsRecord> hourlyRecords = records.stream()
                .filter(record ->
                        "HOURLY".equalsIgnoreCase(record.getGranularity()))
                .toList();

        List<AiInsightItem> insights = new ArrayList<>();

        if (hourlyRecords.isEmpty()) {
            insights.add(new AiInsightItem(
                    "Insufficient analytics data",
                    "No hourly analytics records are available for this branch.",
                    "Generate analytics rollups after tokens have been issued."
            ));

            return insights;
        }

        // Z-score anomaly detection
        if (hourlyRecords.size() >= 3) {

            List<AnalyticsRecord> previousRecords =
                    hourlyRecords.subList(0, hourlyRecords.size() - 1);

            AnalyticsRecord latestRecord =
                    hourlyRecords.get(hourlyRecords.size() - 1);

            double average = previousRecords.stream()
                    .mapToInt(record -> safeInt(record.getTokensIssued()))
                    .average()
                    .orElse(0);

            double variance = previousRecords.stream()
                    .mapToDouble(record -> {
                        double difference =
                                safeInt(record.getTokensIssued()) - average;
                        return difference * difference;
                    })
                    .average()
                    .orElse(0);

            double standardDeviation = Math.sqrt(variance);

            double latestValue =
                    safeInt(latestRecord.getTokensIssued());

            double zScore = 0;

            if (standardDeviation > 0) {
                zScore = (latestValue - average) / standardDeviation;
            }

            if (zScore >= 2) {
                insights.add(new AiInsightItem(
                        "Unusually high queue demand",
                        "The latest hourly token volume is significantly higher than the previous hourly average.",
                        "Consider assigning additional counters during this busy period."
                ));

            } else if (zScore <= -2) {
                insights.add(new AiInsightItem(
                        "Unusually low queue demand",
                        "The latest hourly token volume is significantly lower than the previous hourly average.",
                        "Review counter allocation and staffing requirements."
                ));
            }
        }

        // Basic staffing estimate
        int peakTokens = hourlyRecords.stream()
                .mapToInt(record -> safeInt(record.getTokensIssued()))
                .max()
                .orElse(0);

        BigDecimal averageServiceMinutes =
                averageMetric(
                        hourlyRecords,
                        AnalyticsRecord::getAvgServiceMinutes
                );

        if (peakTokens > 0
                && averageServiceMinutes.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal estimatedCounters =
                    BigDecimal.valueOf(peakTokens)
                            .multiply(averageServiceMinutes)
                            .divide(
                                    BigDecimal.valueOf(60),
                                    0,
                                    RoundingMode.CEILING
                            );

            int requiredCounters =
                    Math.max(1, estimatedCounters.intValue());

            insights.add(new AiInsightItem(
                    "Peak-hour staffing estimate",
                    "The busiest recorded hour had "
                            + peakTokens + " tokens. Based on the average service time, approximately "
                            + requiredCounters + " counters may be needed.",
                    "Review actual counter availability and adjust staffing for peak hours."
            ));

        } else {
            insights.add(new AiInsightItem(
                    "Staffing estimate unavailable",
                    "Average service-time data is not yet sufficient for a staffing estimate.",
                    "Record completed token service times to improve the estimate."
            ));
        }

        if (insights.isEmpty()) {
            insights.add(new AiInsightItem(
                    "Queue operating normally",
                    "No significant token-volume anomaly was detected in the available hourly records.",
                    "Continue monitoring queue demand and service performance."
            ));
        }

        return insights;
    }

    // -----------------------------------------
    // 4. MANUAL ANALYTICS ROLLUP
    // -----------------------------------------

    public String triggerRollup() {
        return rollupScheduler.triggerRollup();
    }

    // -----------------------------------------
    // HELPER METHODS
    // -----------------------------------------

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private BigDecimal calculatePercentage(int count, int total) {

        if (total == 0) {
            return BigDecimal.ZERO;
        }

        return BigDecimal.valueOf(count)
                .multiply(BigDecimal.valueOf(100))
                .divide(
                        BigDecimal.valueOf(total),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    private BigDecimal averageMetric(
            List<AnalyticsRecord> records,
            java.util.function.Function<AnalyticsRecord, BigDecimal> getter) {

        List<BigDecimal> values = records.stream()
                .map(getter)
                .filter(value -> value != null)
                .toList();

        if (values.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = values.stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return total.divide(
                BigDecimal.valueOf(values.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

    // -----------------------------------------
    // 5. TEMPORARY QUEUE REPLAY DIAGNOSTIC
    // -----------------------------------------

    public Long testReplayCount(Long tenantId, Long branchId) {
        return tokenEventRepository.countReplayEvents(
                tenantId,
                branchId
        );
    }
}
