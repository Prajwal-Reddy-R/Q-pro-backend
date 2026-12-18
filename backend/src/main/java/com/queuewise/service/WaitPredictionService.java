package com.queuewise.service;

import com.queuewise.entity.Token;
import com.queuewise.entity.WaitPrediction;
import com.queuewise.repository.TokenRepository;
import com.queuewise.repository.WaitPredictionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DEVELOPER 3 - Wait Time Prediction Service
 * NOTE: Fixed calculation bug (customersAhead * averageServiceMinutes instead of '-').
 * Currently uses a 10-minute default service time; Dev 2's ServiceEntity.avgServiceMins
 * can be plugged in here later.
 */
@Service
public class WaitPredictionService {

    @Autowired
    private WaitPredictionRepository waitPredictionRepository;

    @Autowired
    private TokenRepository tokenRepository;

    public WaitPrediction insert(WaitPrediction waitPrediction) {
        if (waitPrediction.getCalculatedAt() == null) {
            waitPrediction.setCalculatedAt(LocalDateTime.now());
        }
        return waitPredictionRepository.save(waitPrediction);
    }

    public List<WaitPrediction> insertmany(List<WaitPrediction> waitPredictions) {
        waitPredictions.forEach(w -> {
            if (w.getCalculatedAt() == null) w.setCalculatedAt(LocalDateTime.now());
        });
        return waitPredictionRepository.saveAll(waitPredictions);
    }

    public List<WaitPrediction> fetch() {
        return waitPredictionRepository.findAll();
    }

    public WaitPrediction fetchbyid(Long id) {
        return waitPredictionRepository.findById(id).orElse(null);
    }

    public WaitPrediction update(Long id, WaitPrediction w) {
        WaitPrediction existing = waitPredictionRepository.findById(id).orElse(null);
        if (existing != null) {
            if (w.getTenantId() != null) existing.setTenantId(w.getTenantId());
            if (w.getBranchId() != null) existing.setBranchId(w.getBranchId());
            if (w.getTokenId() != null) existing.setTokenId(w.getTokenId());
            if (w.getServiceId() != null) existing.setServiceId(w.getServiceId());
            if (w.getPredictedWaitMinutes() != null) existing.setPredictedWaitMinutes(w.getPredictedWaitMinutes());
            if (w.getWindowStartMinutes() != null) existing.setWindowStartMinutes(w.getWindowStartMinutes());
            if (w.getWindowEndMinutes() != null) existing.setWindowEndMinutes(w.getWindowEndMinutes());
            if (w.getConfidencePct() != null) existing.setConfidencePct(w.getConfidencePct());
            if (w.getEmaServiceMinutes() != null) existing.setEmaServiceMinutes(w.getEmaServiceMinutes());
            return waitPredictionRepository.save(existing);
        }
        return null;
    }

    public String deletebyid(Long id) {
        if (waitPredictionRepository.existsById(id)) {
            waitPredictionRepository.deleteById(id);
            return "deleted successfully";
        }
        return "id not found";
    }

    @Transactional
    public WaitPrediction calculateWaitTime(Long tenantId, Long tokenId) {
        Token token = tokenRepository
                .findByTenantIdAndId(tenantId, tokenId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));

        List<Token> branchTokens = tokenRepository
                .findByTenantIdAndBranchIdOrderByIssuedAtAsc(tenantId, token.getBranchId());

        int averageServiceMinutes = 10;

        long customersAhead = branchTokens.stream()
                .filter(t -> t.getServiceId().equals(token.getServiceId()))
                .filter(t -> !t.getId().equals(tokenId))
                .filter(t ->
                        "CALLED".equals(t.getStatus())
                                || "IN_SERVICE".equals(t.getStatus())
                                || ("READY".equals(t.getStatus())
                                && !Boolean.TRUE.equals(t.getIsRoamLocked())
                                && t.getIssuedAt().isBefore(token.getIssuedAt())))
                .count();

        int predictedWait = (int) customersAhead * averageServiceMinutes;

        if ("COMPLETED".equals(token.getStatus())
                || "IN_SERVICE".equals(token.getStatus())
                || "CALLED".equals(token.getStatus())
                || "CANCELLED".equals(token.getStatus())
                || "NO_SHOW".equals(token.getStatus())) {
            predictedWait = 0;
        }

        int windowStart = (int) Math.floor(predictedWait * 0.8);
        int windowEnd = (int) Math.ceil(predictedWait * 1.2);

        WaitPrediction prediction = new WaitPrediction();
        prediction.setTenantId(tenantId);
        prediction.setBranchId(token.getBranchId());
        prediction.setTokenId(tokenId);
        prediction.setServiceId(token.getServiceId());
        prediction.setPredictedWaitMinutes(predictedWait);
        prediction.setWindowStartMinutes(windowStart);
        prediction.setWindowEndMinutes(windowEnd);
        prediction.setConfidencePct(BigDecimal.valueOf(85.00));
        prediction.setEmaServiceMinutes(BigDecimal.valueOf(averageServiceMinutes));
        prediction.setCalculatedAt(LocalDateTime.now());

        return waitPredictionRepository.save(prediction);
    }
}
