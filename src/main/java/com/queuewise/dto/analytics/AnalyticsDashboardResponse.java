
package com.queuewise.dto.analytics;

import java.math.BigDecimal;
import java.util.List;

public record AnalyticsDashboardResponse(

        BigDecimal queueHealthScore,

        BigDecimal jainsFairnessScore,

        BigDecimal abandonmentRate,

        BigDecimal noShowRate,

        BigDecimal averageWaitMinutes,

        BigDecimal averageServiceMinutes,

        BigDecimal counterUtilizationPct,

        List<HeatmapItem> heatmap,

        List<PeakHourItem> peakHours

) {

    public record HeatmapItem(
            Integer dayOfWeek,
            Integer hour,
            Integer tokenCount
    ) {
    }

    public record PeakHourItem(
            Integer hour,
            Integer tokenCount
    ) {
    }
}
