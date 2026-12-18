package com.queuewise.service;

import com.queuewise.entity.Branch;
import com.queuewise.entity.Tenant;
import com.queuewise.repository.BranchRepository;
import com.queuewise.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * DEVELOPER 1 - Branch / Location Service
 * LINKING NOTE:
 *  - Dev 2 links services, service_edges, and counters to branch.id.
 *  - Dev 3 can call validateBranchAndQr(orgCode, branchId, qrToken) during QR arrival check-in.
 */
@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final RotatingQrService rotatingQrService;

    public Branch createBranch(Branch branch) {
        if (branch.getTenantId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tenantId is required");
        }
        Tenant tenant = tenantRepository.findById(branch.getTenantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tenant not found: " + branch.getTenantId()));
        branch.setTenant(tenant);
        if (branch.getCode() != null) {
            branch.setCode(branch.getCode().trim().toUpperCase());
        }
        if (branch.getQrSecret() == null || branch.getQrSecret().isBlank()) {
            branch.setQrSecret(UUID.randomUUID().toString().substring(0, 8));
        }
        if (branch.getGeofenceRadiusMeters() == null) branch.setGeofenceRadiusMeters(150);
        if (branch.getCutoffMinutes() == null) branch.setCutoffMinutes(30);
        if (branch.getIsActive() == null) branch.setIsActive(true);
        return branchRepository.save(branch);
    }

    public List<Branch> getBranchesByTenant(Long tenantId) {
        return branchRepository.findByTenant_Id(tenantId);
    }

    // Cross-developer helper for Dev 3 arrival verification
    public Branch validateBranchAndQr(String orgCode, Long branchId, String qrToken) {
        Branch branch = branchRepository.findByIdAndTenant_OrgCode(branchId, orgCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found for organization: " + orgCode));
        if (!Boolean.TRUE.equals(branch.getIsActive())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Branch is currently closed");
        }
        if (!rotatingQrService.isQrValid(branch, qrToken)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired lobby QR code");
        }
        return branch;
    }
}
