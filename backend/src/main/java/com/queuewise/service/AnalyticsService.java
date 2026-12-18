package com.queuewise.service;

import com.queuewise.entity.Analytics;
import com.queuewise.repository.AnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    @Autowired
    private AnalyticsRepository analyticsRepository;

    public Analytics insert(Analytics analytics) {
        return analyticsRepository.save(analytics);
    }

    public List<Analytics> insertmany(List<Analytics> analytics) {
        return analyticsRepository.saveAll(analytics);
    }

    public List<Analytics> fetch() {
        return analyticsRepository.findAll();
    }

    public Analytics fetchbyid(Long id) {
        return analyticsRepository.findById(id).orElse(null);
    }

    public Analytics update(Long id, Analytics analytics) {
        Analytics existing = analyticsRepository.findById(id).orElse(null);
        if (existing != null) {
            if (analytics.getTokensIssued() != null) existing.setTokensIssued(analytics.getTokensIssued());
            if (analytics.getTokensCompleted() != null) existing.setTokensCompleted(analytics.getTokensCompleted());
            if (analytics.getTokensNoShow() != null) existing.setTokensNoShow(analytics.getTokensNoShow());
            if (analytics.getTokensAbandoned() != null) existing.setTokensAbandoned(analytics.getTokensAbandoned());
            if (analytics.getAvgWaitMinutes() != null) existing.setAvgWaitMinutes(analytics.getAvgWaitMinutes());
            if (analytics.getAvgServiceMinutes() != null) existing.setAvgServiceMinutes(analytics.getAvgServiceMinutes());
            if (analytics.getQueueHealthScore() != null) existing.setQueueHealthScore(analytics.getQueueHealthScore());
            if (analytics.getJainsFairnessScore() != null) existing.setJainsFairnessScore(analytics.getJainsFairnessScore());
            if (analytics.getCounterUtilizationPct() != null) existing.setCounterUtilizationPct(analytics.getCounterUtilizationPct());
            return analyticsRepository.save(existing);
        }
        return null;
    }

    public String delete(Long id) {
        if (analyticsRepository.existsById(id)) {
            analyticsRepository.deleteById(id);
            return "data deleted successfully";
        }
        return "does not exists";
    }
}
