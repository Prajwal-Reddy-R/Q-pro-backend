package com.queuewise.service;

import com.queuewise.entity.Counter;
import com.queuewise.repository.CounterRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CounterService {

    @Autowired
    private CounterRepository counterRepository;

    public Counter insert(Counter counter) {
        return counterRepository.save(counter);
    }

    public List<Counter> insertmany(List<Counter> counters) {
        return counterRepository.saveAll(counters);
    }

    public Counter fetch(Long id) {
        return counterRepository.findById(id).orElse(null);
    }

    public List<Counter> fetchall() {
        return counterRepository.findAll();
    }

    public Counter update(Long id, Counter counter) {
        Counter existing = counterRepository.findById(id).orElse(null);
        if (existing != null) {
            if (counter.getBranchId() != null) existing.setBranchId(counter.getBranchId());
            if (counter.getServiceId() != null) existing.setServiceId(counter.getServiceId());
            if (counter.getAssignedStaffId() != null) existing.setAssignedStaffId(counter.getAssignedStaffId());
            if (counter.getCounterCode() != null) existing.setCounterCode(counter.getCounterCode());
            if (counter.getCounterLabel() != null) existing.setCounterLabel(counter.getCounterLabel());
            if (counter.getStatus() != null) existing.setStatus(counter.getStatus());
            if (counter.getIsWheelchairAccessible() != null) existing.setIsWheelchairAccessible(counter.getIsWheelchairAccessible());
            if (counter.getCurrentTokenId() != null) existing.setCurrentTokenId(counter.getCurrentTokenId());
            return counterRepository.save(existing);
        }
        return null;
    }

    public Counter delete(Long id) {
        Counter existing = counterRepository.findById(id).orElse(null);
        if (existing != null) {
            counterRepository.deleteById(id);
            return existing;
        }
        return null;
    }

    public Counter changeStatus(Long id, String status) {
        Counter existing = counterRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setStatus(status);
            return counterRepository.save(existing);
        }
        return null;
    }
}
