package com.queuewise.service;

import com.queuewise.entity.Analytics;

import com.queuewise.repository.AnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsService {

    @Autowired
    AnalyticsRepository analyticsRepository;


    public Analytics insert(Analytics analytics) {

        return analyticsRepository.save(analytics);
    }


    public List<Analytics> insertmany(List<Analytics> analytics) {

        return analyticsRepository.saveAll(analytics);
    }


    public List<Analytics> fetch() {

        return analyticsRepository.findAll();
    }


    public Analytics fetchbyid(Integer id) {
        return analyticsRepository.findById(id).orElse(null);
    }


    public Analytics update(Integer id, Analytics analytics) {

        Analytics analytics1 =
                analyticsRepository.findById(id).orElse(null);

        if (analytics1 != null) {
            analytics1.setMetricName(analytics.getMetricName());
            analytics1.setMetricValue(analytics.getMetricValue());

            return analyticsRepository.save(analytics1);
        }

        return null;
    }

    // Delete analytics record
    public String delete(Integer id) {

        if (analyticsRepository.existsById(id)) {
            analyticsRepository.deleteById(id);
            return "data deleted successfully";
        }

        return "does not exists";
    }
}
