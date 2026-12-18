package com.queuewise.controller;

import com.queuewise.entity.Branch;
import com.queuewise.entity.Tenant;
import com.queuewise.service.BranchService;
import com.queuewise.service.RotatingQrService;
import com.queuewise.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * DEVELOPER 1 - Tenant, Branch & Rotating Lobby QR Endpoints (/api/*)
 * FRONTEND LINK:
 *  - Used by Dev 1: auth/admin/kiosk pages
 *  - Shared with Dev 2 & Dev 3: /api/tenants/{tenantId}/branches fills branch dropdowns
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TenantBranchController {

    private final TenantService tenantService;
    private final BranchService branchService;
    private final RotatingQrService rotatingQrService;

    @PostMapping("/tenants")
    public Tenant createTenant(@RequestBody Tenant tenant) {
        return tenantService.createTenant(tenant);
    }

    @GetMapping("/tenants")
    public List<Tenant> getAllTenants() {
        return tenantService.getAllTenants();
    }

    @PostMapping("/branches")
    public Branch createBranch(@RequestBody Branch branch) {
        return branchService.createBranch(branch);
    }

    @GetMapping("/tenants/{tenantId}/branches")
    public List<Branch> getBranchesByTenant(@PathVariable Long tenantId) {
        return branchService.getBranchesByTenant(tenantId);
    }

    @GetMapping("/branches/{branchId}/qr")
    public Map<String, String> getBranchQr(@PathVariable Long branchId) {
        return Map.of("qrToken", rotatingQrService.generateBranchQrToken(branchId));
    }
}
