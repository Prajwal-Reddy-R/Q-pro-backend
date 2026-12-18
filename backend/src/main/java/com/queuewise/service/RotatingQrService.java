package com.queuewise.service;

import com.queuewise.entity.Branch;
import com.queuewise.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

/**
 * DEVELOPER 1 - Rotating 5-Minute Lobby QR Service
 * LINKING NOTE: Called by TenantBranchController (/api/branches/{branchId}/qr)
 * and BranchService.validateBranchAndQr(...) which Dev 3 can call on check-in.
 */
@Service
@RequiredArgsConstructor
public class RotatingQrService {

    private final BranchRepository branchRepository;

    public String generateBranchQrToken(Long branchId) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Branch not found: " + branchId));
        long timeBucket = Instant.now().getEpochSecond() / 300;
        String secret = branch.getQrSecret();
        return branch.getCode() + "-" + timeBucket + "-" + Math.abs((secret + timeBucket).hashCode());
    }

    public boolean isQrValid(Branch branch, String qrToken) {
        if (qrToken == null || qrToken.isBlank()) return false;
        long currentBucket = Instant.now().getEpochSecond() / 300;
        String secret = branch.getQrSecret();
        String expectedCurrent = branch.getCode() + "-" + currentBucket + "-" + Math.abs((secret + currentBucket).hashCode());
        String expectedPrevious = branch.getCode() + "-" + (currentBucket - 1) + "-" + Math.abs((secret + (currentBucket - 1)).hashCode());
        return qrToken.equals(expectedCurrent) || qrToken.equals(expectedPrevious);
    }
}
