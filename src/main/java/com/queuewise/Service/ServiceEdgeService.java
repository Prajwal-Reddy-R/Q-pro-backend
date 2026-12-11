package com.queuewise.Service;

import com.queuewise.Entity.ServiceEdge;
import com.queuewise.Repository.ServiceEdgeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceEdgeService {

    @Autowired
    ServiceEdgeRepository serviceEdgeRepository;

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

        ServiceEdge existing =
                serviceEdgeRepository.findById(id).orElse(null);

        if (existing != null) {

            existing.setFromServiceId(serviceEdge.getFromServiceId());
            existing.setToServiceId(serviceEdge.getToServiceId());
            existing.setTransitionWalkMins(serviceEdge.getTransitionWalkMins());
            existing.setIsMandatory(serviceEdge.getIsMandatory());

            return serviceEdgeRepository.save(existing);
        }

        return null;
    }

    public ServiceEdge delete(Long id) {

        ServiceEdge existing =
                serviceEdgeRepository.findById(id).orElse(null);

        if (existing != null) {

            serviceEdgeRepository.deleteById(id);

            return existing;
        }

        return null;
    }
}