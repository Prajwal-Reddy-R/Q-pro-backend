package com.queuewise.Service;
import com.queuewise.Entity.TokenReadinessCheck;
import com.queuewise.Repository.TokenReadinessCheckRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TokenReadinessCheckService {

    @Autowired
    TokenReadinessCheckRepository tokenReadinessCheckRepository;

    // Insert one readiness check
    public TokenReadinessCheck insert(TokenReadinessCheck check) {
        return tokenReadinessCheckRepository.save(check);
    }

    // Insert multiple readiness checks
    public List<TokenReadinessCheck> insertmany(List<TokenReadinessCheck> checks) {
        return tokenReadinessCheckRepository.saveAll(checks);
    }

    // Fetch readiness check by ID
    public TokenReadinessCheck fetch(Long id) {
        return tokenReadinessCheckRepository.findById(id).orElse(null);
    }

    // Fetch all readiness checks
    public List<TokenReadinessCheck> fetchall() {
        return tokenReadinessCheckRepository.findAll();
    }

    // Update readiness check
    public TokenReadinessCheck update(Long id, TokenReadinessCheck check) {

        TokenReadinessCheck existing =
                tokenReadinessCheckRepository.findById(id).orElse(null);

        if (existing != null) {
            existing.setReadinessStatus(check.getReadinessStatus());
            existing.setMissingDocsJson(check.getMissingDocsJson());
            existing.setGuidanceText(check.getGuidanceText());

            return tokenReadinessCheckRepository.save(existing);
        }

        return null;
    }

    // Delete readiness check
    public TokenReadinessCheck delete(Long id) {

        TokenReadinessCheck existing =
                tokenReadinessCheckRepository.findById(id).orElse(null);

        if (existing != null) {
            tokenReadinessCheckRepository.deleteById(id);
            return existing;
        }

        return null;
    }
}
