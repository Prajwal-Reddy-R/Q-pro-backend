
package com.queuewise.dto.analytics;

import java.util.List;

public record AiForecastResponse(

        String metricName,

        List<Double> predictedValues,

        List<Integer> recommendedStaffCount,

        String forecastSummary

) {
}
