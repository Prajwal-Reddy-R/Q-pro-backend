package com.queuewise.service;

import com.queuewise.entity.ServiceEdge;
import com.queuewise.repository.ServiceEdgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceEdgeService {

    @Autowired
    private ServiceEdgeRepository serviceEdgeRepository;

    public ServiceEdge insert(ServiceEdge serviceEdge) {
        return serviceEdgeRepository.save(serviceEdge);
    }

    public List<ServiceEdge> insertmany(List<ServiceEdge> serviceEdges) {
        return serviceEdgeRepository.saveAll(serviceEdges);
    }

    public ServiceEdge fetch(Long id) {
        return serviceEdgeRepository.findById(id).orElse(null);
    }

    public List<ServiceEdge> fetchall() {
        return serviceEdgeRepository.findAll();
    }

    public ServiceEdge update(Long id, ServiceEdge serviceEdge) {
        ServiceEdge existing = serviceEdgeRepository.findById(id).orElse(null);
        if (existing != null) {
            if (serviceEdge.getBranchId() != null) existing.setBranchId(serviceEdge.getBranchId());
            if (serviceEdge.getFromServiceId() != null) existing.setFromServiceId(serviceEdge.getFromServiceId());
            if (serviceEdge.getToServiceId() != null) existing.setToServiceId(serviceEdge.getToServiceId());
            if (serviceEdge.getTransitionWalkMins() != null) existing.setTransitionWalkMins(serviceEdge.getTransitionWalkMins());
            if (serviceEdge.getIsMandatory() != null) existing.setIsMandatory(serviceEdge.getIsMandatory());
            return serviceEdgeRepository.save(existing);
        }
        return null;
    }

    public ServiceEdge delete(Long id) {
        ServiceEdge existing = serviceEdgeRepository.findById(id).orElse(null);
        if (existing != null) {
            serviceEdgeRepository.deleteById(id);
            return existing;
        }
        return null;
    }
}
