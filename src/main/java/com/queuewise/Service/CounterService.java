package com.queuewise.Service;
import com.queuewise.Entity.Counter;
import com.queuewise.Repository.CounterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CounterService {

    @Autowired
    CounterRepository counterRepository;

    // Insert one counter
    public Counter insert(Counter counter) {
        return counterRepository.save(counter);
    }

    // Insert multiple counters
    public List<Counter> insertmany(List<Counter> counters) {
        return counterRepository.saveAll(counters);
    }

    // Fetch counter by ID
    public Counter fetch(Long id) {
        return counterRepository.findById(id).orElse(null);
    }

    // Fetch all counters
    public List<Counter> fetchall() {
        return counterRepository.findAll();
    }

    // Update counter
    public Counter update(Long id, Counter counter) {

        Counter existing = counterRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setBranchId(counter.getBranchId());
            existing.setServiceId(counter.getServiceId());
            existing.setAssignedStaffId(counter.getAssignedStaffId());
            existing.setCounterLabel(counter.getCounterLabel());
            existing.setStatus(counter.getStatus());
            existing.setIsWheelchairAccessible(counter.getIsWheelchairAccessible());
            existing.setIsExpressLane(counter.getIsExpressLane());
            existing.setCognitiveLoadPct(counter.getCognitiveLoadPct());

            return counterRepository.save(existing);
        }

        return null;
    }

    // Delete counter
    public Counter delete(Long id) {

        Counter existing = counterRepository.findById(id).orElse(null);

        if (existing != null) {
            counterRepository.deleteById(id);
            return existing;
        }

        return null;
    }

    // Change counter status
    public Counter changeStatus(Long id, String status) {

        Counter existing = counterRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setStatus(status);
            return counterRepository.save(existing);
        }

        return null;
    }
}
