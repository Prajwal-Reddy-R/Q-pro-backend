package com.queuewise.service;

import com.queuewise.entity.Branch;
import com.queuewise.repository.BranchRepository;
import com.queuewise.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final TenantRepository tenantRepository;
    private final RotatingQrService rotatingQrService;

    public Branch createBranch(Branch branch) {
        branch.setTenant(tenantRepository.getReferenceById(branch.getTenantId()));
        if (branch.getQrSecret() == null || branch.getQrSecret().isBlank()) {
            branch.setQrSecret(UUID.randomUUID().toString().substring(0, 8));
        }
        return branchRepository.save(branch);
    }

    public List<Branch> getBranchesByTenant(Long tenantId) {
        return branchRepository.findByTenant_Id(tenantId);
    }

    // Crosspoint method called by Dev 3 (PublicJoinService)
// In BranchService.java — replace getIsOpen() with getIsActive()
public Branch validateBranchAndQr(String orgCode, Long branchId, String qrToken) {
    Branch branch = branchRepository.findByIdAndTenant_OrgCode(branchId, orgCode)
            .orElseThrow(() -> new RuntimeException("Branch not found for organization: " + orgCode));
    if (!Boolean.TRUE.equals(branch.getIsActive())) {
        throw new RuntimeException("Branch is currently closed");
    }
    if (!rotatingQrService.isQrValid(branch, qrToken)) {
        throw new RuntimeException("Invalid or expired lobby QR code");
    }
    return branch;
}
}
