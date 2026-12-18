package com.queuewise.service;

import com.queuewise.entity.ServiceEntity;
import com.queuewise.repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * DEVELOPER 2 - Service Catalog Service
 * LINKING NOTE: In schema.sql, tokens has ON DELETE CASCADE to services.
 * Test DELETE on service id=5 (DENT, 0 active tokens) rather than id=1 (GEN)!
 */
@Service
public class ServiceService {

    @Autowired
    private ServiceRepository serviceRepository;

    public ServiceEntity insert(ServiceEntity service) {
        return serviceRepository.save(service);
    }

    public List<ServiceEntity> insertmany(List<ServiceEntity> services) {
        return serviceRepository.saveAll(services);
    }

    public ServiceEntity fetch(Long id) {
        return serviceRepository.findById(id).orElse(null);
    }

    public List<ServiceEntity> fetchall() {
        return serviceRepository.findAll();
    }

    public ServiceEntity update(Long id, ServiceEntity service) {
        ServiceEntity existing = serviceRepository.findById(id).orElse(null);
        if (existing != null) {
            if (service.getServiceCode() != null) existing.setServiceCode(service.getServiceCode());
            if (service.getServiceName() != null) existing.setServiceName(service.getServiceName());
            if (service.getDescription() != null) existing.setDescription(service.getDescription());
            if (service.getAvgServiceMins() != null) existing.setAvgServiceMins(service.getAvgServiceMins());
            if (service.getRequiredDocs() != null) existing.setRequiredDocs(service.getRequiredDocs());
            if (service.getOptionalDocs() != null) existing.setOptionalDocs(service.getOptionalDocs());
            if (service.getIsActive() != null) existing.setIsActive(service.getIsActive());
            return serviceRepository.save(existing);
        }
        return null;
    }

    public ServiceEntity delete(Long id) {
        ServiceEntity existing = serviceRepository.findById(id).orElse(null);
        if (existing != null) {
            serviceRepository.deleteById(id);
            return existing;
        }
        return null;
    }
}
