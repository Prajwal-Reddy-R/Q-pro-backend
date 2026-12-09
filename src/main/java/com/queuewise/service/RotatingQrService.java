package com.queuewise.service;

import com.queuewise.entity.Branch;
import com.queuewise.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RotatingQrService {

    private final BranchRepository branchRepository;

    // Generates a 5-minute time-window QR token for a branch
   
public String generateBranchQrToken(Long branchId) {
    Branch branch = branchRepository.findById(branchId)
            .orElseThrow(() -> new RuntimeException("Branch not found: " + branchId));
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