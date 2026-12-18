package com.queuewise.service;

import com.queuewise.entity.Tenant;
import com.queuewise.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * DEVELOPER 1 - Organization / Tenant Service
 * LINKING NOTE: tenant.id is the parent foreign key referenced by:
 *   - Dev 1: branches, users, password_reset_tokens
 *   - Dev 2: services, service_edges, counters, token_readiness_checks
 *   - Dev 3: service_sequences, tokens, token_events, wait_predictions
 *   - Dev 4: customers, notifications, feedback, analytics
 */
@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public Tenant createTenant(Tenant tenant) {
        if (tenant.getOrgCode() == null || tenant.getOrgCode().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "orgCode is required");
        }
        if (tenant.getName() == null || tenant.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        String normalizedCode = tenant.getOrgCode().trim().toUpperCase();
        if (tenantRepository.findByOrgCode(normalizedCode).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Organization code already exists: " + normalizedCode);
        }
        tenant.setOrgCode(normalizedCode);
        if (tenant.getVipEnabled() == null) tenant.setVipEnabled(false);
        if (tenant.getMaxActiveTokens() == null) tenant.setMaxActiveTokens(1);
        if (tenant.getNoShowGraceSeconds() == null) tenant.setNoShowGraceSeconds(90);
        if (tenant.getPriorityGraceSeconds() == null) tenant.setPriorityGraceSeconds(180);
        if (tenant.getAutoDispatchSeconds() == null) tenant.setAutoDispatchSeconds(15);
        return tenantRepository.save(tenant);
    }

    public Tenant getTenantById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found: " + id));
    }

    public List<Tenant> getAllTenants() {
        return tenantRepository.findAll();
    }
}
