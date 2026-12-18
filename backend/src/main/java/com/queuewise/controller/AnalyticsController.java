package com.queuewise.controller;

import com.queuewise.entity.Analytics;
import com.queuewise.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DEVELOPER 4 - Analytics Rollup CRUD (/analytics/*)
 * LINKING NOTE: References tenantId & branchId (Dev 1) and optional serviceId (Dev 2).
 * FRONTEND LINK: Used by dev4-analytics-feedback/api/analyticsApi.js
 */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @PostMapping("/insert")
    public Analytics insert(@RequestBody Analytics analytics) {
        return analyticsService.insert(analytics);
    }

    @PostMapping("/insertmany")
    public List<Analytics> insertmany(@RequestBody List<Analytics> analytics) {
        return analyticsService.insertmany(analytics);
    }

    @GetMapping("/fetch")
    public List<Analytics> fetch() {
        return analyticsService.fetch();
    }

    @GetMapping("/fetchbyid/{id}")
    public Analytics fetchbyid(@PathVariable Long id) {
        return analyticsService.fetchbyid(id);
    }

    @PutMapping("/update/{id}")
    public Analytics update(@PathVariable Long id, @RequestBody Analytics analytics) {
        return analyticsService.update(id, analytics);
    }

    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        return analyticsService.delete(id);
    }
}
