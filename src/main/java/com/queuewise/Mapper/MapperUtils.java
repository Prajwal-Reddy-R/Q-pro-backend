
package com.queuewise.Mapper;

import com.queuewise.Entity.AnalyticsRecord;

import com.queuewise.dto.analytics.AnalyticsDashboardResponse;
import com.queuewise.dto.analytics.AiInsightItem;
import com.queuewise.dto.analytics.AiForecastResponse;

import java.util.List;

public class MapperUtils {

    // Convert AnalyticsRecord into HeatmapItem
    public static AnalyticsDashboardResponse.HeatmapItem toHeatmapItem(
            AnalyticsRecord record) {

        return new AnalyticsDashboardResponse.HeatmapItem(
                record.getBucketDate() != null
                        ? record.getBucketDate().getDayOfWeek().getValue()
                        : null,

                record.getBucketHour(),

                record.getTokensIssued() != null
                        ? record.getTokensIssued()
                        : 0
        );
    }


    // Convert hour and token count into PeakHourItem
    public static AnalyticsDashboardResponse.PeakHourItem toPeakHourItem(
            Integer hour,
            Integer tokenCount) {

        return new AnalyticsDashboardResponse.PeakHourItem(
                hour,
                tokenCount
        );
    }


    // Create AI Insight Item
    public static AiInsightItem toAiInsightItem(
            String title,
            String description,
            String recommendation) {

        return new AiInsightItem(
                title,
                description,
                recommendation
        );
    }


    // Create AI Forecast Response
    public static AiForecastResponse toAiForecastResponse(
            String metricName,
            List<Double> predictedValues,
            List<Integer> recommendedStaffCount,
            String forecastSummary) {

        return new AiForecastResponse(
                metricName,
                predictedValues,
                recommendedStaffCount,
                forecastSummary
        );
    }
}
