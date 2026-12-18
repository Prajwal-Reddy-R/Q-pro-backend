package com.queuewise.service;

import com.queuewise.entity.TokenReadinessCheck;
import com.queuewise.repository.TokenReadinessCheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TokenReadinessCheckService {

    @Autowired
    private TokenReadinessCheckRepository tokenReadinessCheckRepository;

    public TokenReadinessCheck insert(TokenReadinessCheck check) {
        return tokenReadinessCheckRepository.save(check);
    }

    public List<TokenReadinessCheck> insertmany(List<TokenReadinessCheck> checks) {
        return tokenReadinessCheckRepository.saveAll(checks);
    }

    public TokenReadinessCheck fetch(Long id) {
        return tokenReadinessCheckRepository.findById(id).orElse(null);
    }

    public List<TokenReadinessCheck> fetchall() {
        return tokenReadinessCheckRepository.findAll();
    }

    public TokenReadinessCheck update(Long id, TokenReadinessCheck check) {
        TokenReadinessCheck existing = tokenReadinessCheckRepository.findById(id).orElse(null);
        if (existing != null) {
            if (check.getDocumentName() != null) existing.setDocumentName(check.getDocumentName());
            if (check.getIsRequired() != null) existing.setIsRequired(check.getIsRequired());
            if (check.getIsVerified() != null) {
                existing.setIsVerified(check.getIsVerified());
                if (Boolean.TRUE.equals(check.getIsVerified()) && existing.getVerifiedAt() == null) {
                    existing.setVerifiedAt(LocalDateTime.now());
                }
            }
            if (check.getVerifiedByUserId() != null) existing.setVerifiedByUserId(check.getVerifiedByUserId());
            if (check.getRemarks() != null) existing.setRemarks(check.getRemarks());
            return tokenReadinessCheckRepository.save(existing);
        }
        return null;
    }

    public TokenReadinessCheck delete(Long id) {
        TokenReadinessCheck existing = tokenReadinessCheckRepository.findById(id).orElse(null);
        if (existing != null) {
            tokenReadinessCheckRepository.deleteById(id);
            return existing;
        }
        return null;
    }
}
