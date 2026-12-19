
package com.queuewise.Controller;

import com.queuewise.Service.analytics.AiAnalyticsAndReplayService;
import com.queuewise.Entity.TokenEvent;
import com.queuewise.dto.analytics.AnalyticsDashboardResponse;
import com.queuewise.dto.analytics.AiInsightItem;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin/analytics")
public class AnalyticsAndAiController {

    @Autowired
    private AiAnalyticsAndReplayService aiAnalyticsAndReplayService;

    // 1. Analytics Dashboard
    @GetMapping("/dashboard")
    public AnalyticsDashboardResponse getDashboard(
            @RequestParam Long tenantId,
            @RequestParam Long branchId) {

        return aiAnalyticsAndReplayService.getDashboardMetrics(
                tenantId, branchId
        );
    }

    // 2. Queue Replay
    @GetMapping("/replay")
    public List<TokenEvent> getQueueReplay(
            @RequestParam Long tenantId,
            @RequestParam Long branchId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime) {

        return aiAnalyticsAndReplayService.getQueueReplay(
                tenantId, branchId, startTime, endTime
        );
    }

    // 3. AI Queue Insights
    @GetMapping("/ai-insights")
    public List<AiInsightItem> getAiInsights(
            @RequestParam Long tenantId,
            @RequestParam Long branchId) {

        return aiAnalyticsAndReplayService.getAiInsights(
                tenantId, branchId
        );
    }

    // 4. Manual Analytics Rollup
    @PostMapping("/trigger-rollup")
    public String triggerRollup() {

        return aiAnalyticsAndReplayService.triggerRollup();
    }

    // 5. Temporary Queue Replay Count Diagnostic
    @GetMapping("/replay-count-test")
    public Long testReplayCount(
            @RequestParam Long tenantId,
            @RequestParam Long branchId) {

        return aiAnalyticsAndReplayService.testReplayCount(
                tenantId,
                branchId
        );
    }
}

