package com.queuewise.service;

import com.queuewise.entity.ServiceSequence;
import com.queuewise.repository.ServiceSequenceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * DEVELOPER 3 - Concurrency-Safe Token Sequence Service
 * Uses PESSIMISTIC_WRITE lock on service_sequences row so two simultaneous
 * bookings never receive the same token number (e.g., GEN-006).
 */
@Service
public class ServiceSequenceService {

    @Autowired
    private ServiceSequenceRepository serviceSequenceRepository;

    public ServiceSequence insert(ServiceSequence serviceSequence) {
        return serviceSequenceRepository.save(serviceSequence);
    }

    public List<ServiceSequence> insertmany(List<ServiceSequence> serviceSequences) {
        return serviceSequenceRepository.saveAll(serviceSequences);
    }

    public List<ServiceSequence> fetch() {
        return serviceSequenceRepository.findAll();
    }

    public ServiceSequence fetchbyid(Long id) {
        return serviceSequenceRepository.findById(id).orElse(null);
    }

    public ServiceSequence update(Long id, ServiceSequence s) {
        ServiceSequence existing = serviceSequenceRepository.findById(id).orElse(null);
        if (existing != null) {
            if (s.getTenantId() != null) existing.setTenantId(s.getTenantId());
            if (s.getBranchId() != null) existing.setBranchId(s.getBranchId());
            if (s.getServiceId() != null) existing.setServiceId(s.getServiceId());
            if (s.getSequenceDate() != null) existing.setSequenceDate(s.getSequenceDate());
            if (s.getLastNumber() != null) existing.setLastNumber(s.getLastNumber());
            return serviceSequenceRepository.save(existing);
        }
        return null;
    }

    public String deletebyid(Long id) {
        if (serviceSequenceRepository.existsById(id)) {
            serviceSequenceRepository.deleteById(id);
            return "deleted successfully";
        }
        return "id not found";
    }

    @Transactional
    public String generateTokenNumber(
            Long tenantId,
            Long branchId,
            Long serviceId,
            String serviceCode) {

        LocalDate today = LocalDate.now();

        serviceSequenceRepository.initializeSequence(tenantId, branchId, serviceId, today);

        ServiceSequence sequence = serviceSequenceRepository.findSequenceForUpdate(
                tenantId, branchId, serviceId, today
        ).orElseThrow(() -> new IllegalStateException("Service sequence not found"));

        int nextNumber = sequence.getLastNumber() + 1;
        sequence.setLastNumber(nextNumber);
        serviceSequenceRepository.save(sequence);

        return String.format("%s-%03d", serviceCode, nextNumber);
    }
}
