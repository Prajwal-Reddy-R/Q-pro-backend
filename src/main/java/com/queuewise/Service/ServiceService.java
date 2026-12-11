package com.queuewise.Service;
import com.queuewise.Entity.ServiceEntity;
import com.queuewise.Repository.ServiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceService {

    @Autowired
    ServiceRepository serviceRepository;

    // Insert one service
    public ServiceEntity insert(ServiceEntity service) {
        return serviceRepository.save(service);
    }

    // Insert multiple services
    public List<ServiceEntity> insertmany(List<ServiceEntity> services) {
        return serviceRepository.saveAll(services);
    }

    // Fetch service by ID
    public ServiceEntity fetch(Long id) {
        return serviceRepository.findById(id).orElse(null);
    }

    // Fetch all services
    public List<ServiceEntity> fetchall() {
        return serviceRepository.findAll();
    }

    // Update service
    public ServiceEntity update(Long id, ServiceEntity service) {

        ServiceEntity existing = serviceRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setServiceCode(service.getServiceCode());
            existing.setServiceName(service.getServiceName());
            existing.setAvgServiceMins(service.getAvgServiceMins());
            existing.setEmaServiceMins(service.getEmaServiceMins());
            existing.setDailyCapacity(service.getDailyCapacity());
            existing.setWalkinReservePct(service.getWalkinReservePct());
            existing.setOnlineBookingEnabled(service.getOnlineBookingEnabled());
            existing.setWalkinEnabled(service.getWalkinEnabled());
            existing.setRequiredDocsJson(service.getRequiredDocsJson());
            existing.setOptionalDocsJson(service.getOptionalDocsJson());
            existing.setIsActive(service.getIsActive());

            return serviceRepository.save(existing);
        }

        return null;
    }

    // Delete service
    public ServiceEntity delete(Long id) {

        ServiceEntity existing = serviceRepository.findById(id).orElse(null);

        if (existing != null) {
            serviceRepository.deleteById(id);
            return existing;
        }

        return null;
    }
}
