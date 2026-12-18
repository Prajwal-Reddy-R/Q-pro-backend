package com.queuewise.service;

import com.queuewise.entity.Token;
import com.queuewise.entity.TokenEvent;
import com.queuewise.repository.TokenEventRepository;
import com.queuewise.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * DEVELOPER 3 - Core Token Queue Engine
 * LINKING NOTE:
 *  - Uses tenantId & branchId from Dev 1, serviceId & counterId from Dev 2, customerId from Dev 4.
 *  - When calling checkInToken(), Dev 3 can also validate rotating QR codes using Dev 1's BranchService.validateBranchAndQr().
 */
@Service
public class TokenService {

    @Autowired
    private TokenRepository tokenRepository;

    @Autowired
    private TokenEventRepository tokenEventRepository;

    @Autowired
    private ServiceSequenceService serviceSequenceService;

    private final SecureRandom random = new SecureRandom();

    public Token insert(Token token) {
        return tokenRepository.save(token);
    }

    public List<Token> insertmany(List<Token> tokens) {
        return tokenRepository.saveAll(tokens);
    }

    public List<Token> fetch() {
        return tokenRepository.findAll();
    }

    public Token fetchbyid(Long id) {
        return tokenRepository.findById(id).orElse(null);
    }

    public Token update(Long id, Token t) {
        Token token = tokenRepository.findById(id).orElse(null);
        if (token != null) {
            if (t.getTenantId() != null) token.setTenantId(t.getTenantId());
            if (t.getBranchId() != null) token.setBranchId(t.getBranchId());
            if (t.getServiceId() != null) token.setServiceId(t.getServiceId());
            if (t.getCustomerId() != null) token.setCustomerId(t.getCustomerId());
            if (t.getCounterId() != null) token.setCounterId(t.getCounterId());
            if (t.getTokenNumber() != null) token.setTokenNumber(t.getTokenNumber());
            if (t.getRecoveryPin() != null) token.setRecoveryPin(t.getRecoveryPin());
            if (t.getSource() != null) token.setSource(t.getSource());
            if (t.getClientSyncId() != null) token.setClientSyncId(t.getClientSyncId());
            if (t.getStatus() != null) token.setStatus(t.getStatus());
            if (t.getPriorityTier() != null) token.setPriorityTier(t.getPriorityTier());
            if (t.getPriorityVerified() != null) token.setPriorityVerified(t.getPriorityVerified());
            if (t.getEffectivePriorityScore() != null) token.setEffectivePriorityScore(t.getEffectivePriorityScore());
            if (t.getIsRoamLocked() != null) token.setIsRoamLocked(t.getIsRoamLocked());
            if (t.getRoamUntil() != null) token.setRoamUntil(t.getRoamUntil());
            if (t.getSnoozeCount() != null) token.setSnoozeCount(t.getSnoozeCount());
            if (t.getRecoveryCount() != null) token.setRecoveryCount(t.getRecoveryCount());
            if (t.getArrivedAt() != null) token.setArrivedAt(t.getArrivedAt());
            if (t.getCalledAt() != null) token.setCalledAt(t.getCalledAt());
            if (t.getServiceStartedAt() != null) token.setServiceStartedAt(t.getServiceStartedAt());
            if (t.getCompletedAt() != null) token.setCompletedAt(t.getCompletedAt());
            if (t.getGraceExpiresAt() != null) token.setGraceExpiresAt(t.getGraceExpiresAt());
            return tokenRepository.save(token);
        }
        return null;
    }

    public String deletebyid(Long id) {
        if (tokenRepository.existsById(id)) {
            tokenRepository.deleteById(id);
            return "deleted successfully";
        }
        return "id not found";
    }

    @Transactional
    public Token issueToken(
            Long tenantId,
            Long branchId,
            Long serviceId,
            Long customerId,
            String serviceCode,
            String source) {

        if (!"ONLINE".equals(source)
                && !"APPOINTMENT".equals(source)
                && !"WALK_IN".equals(source)) {
            throw new IllegalArgumentException("Invalid token source");
        }

        String tokenNumber = serviceSequenceService.generateTokenNumber(
                tenantId,
                branchId,
                serviceId,
                serviceCode
        );

        String recoveryPin = String.format("%04d", random.nextInt(10000));

        Token token = new Token();
        token.setTenantId(tenantId);
        token.setBranchId(branchId);
        token.setServiceId(serviceId);
        token.setCustomerId(customerId);
        token.setTokenNumber(tokenNumber);
        token.setRecoveryPin(recoveryPin);
        token.setSource(source);
        token.setPriorityTier("REGULAR");
        token.setPriorityVerified(false);
        token.setEffectivePriorityScore(10);
        token.setIsRoamLocked(false);
        token.setSnoozeCount(0);
        token.setRecoveryCount(0);
        token.setIssuedAt(LocalDateTime.now());

        if ("WALK_IN".equals(source)) {
            token.setStatus("READY");
            token.setArrivedAt(LocalDateTime.now());
        } else {
            token.setStatus("BOOKED");
        }

        Token savedToken = tokenRepository.save(token);
        logTokenEvent(savedToken, "TOKEN_ISSUED", null, savedToken.getStatus());
        return savedToken;
    }

    private void logTokenEvent(
            Token token,
            String eventType,
            String fromStatus,
            String toStatus) {

        TokenEvent event = new TokenEvent();
        event.setTenantId(token.getTenantId());
        event.setBranchId(token.getBranchId());
        event.setTokenId(token.getId());
        event.setCounterId(token.getCounterId());
        event.setEventType(eventType);
        event.setFromStatus(fromStatus);
        event.setToStatus(toStatus);
        tokenEventRepository.save(event);
    }

    @Transactional
    public Token checkInToken(Long tenantId, Long tokenId) {
        Token token = tokenRepository
                .findByTenantIdAndId(tenantId, tokenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Token not found"
                ));

        if (!"BOOKED".equals(token.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only BOOKED tokens can check in"
            );
        }

        String previousStatus = token.getStatus();
        token.setStatus("READY");
        token.setArrivedAt(LocalDateTime.now());

        Token savedToken = tokenRepository.save(token);
        logTokenEvent(savedToken, "ARRIVAL_CHECK_IN", previousStatus, "READY");
        return savedToken;
    }

    @Transactional
    public Token callNextToken(
            Long tenantId,
            Long branchId,
            Long serviceId,
            Long counterId) {

        List<Token> branchTokens = tokenRepository
                .findByTenantIdAndBranchIdOrderByIssuedAtAsc(tenantId, branchId);

        boolean counterBusy = branchTokens.stream()
                .anyMatch(token ->
                        counterId.equals(token.getCounterId())
                                && ("CALLED".equals(token.getStatus())
                                || "IN_SERVICE".equals(token.getStatus())
                                || "NO_SHOW_GRACE".equals(token.getStatus()))
                );

        if (counterBusy) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Counter is already occupied"
            );
        }

        List<Token> waitingTokens = tokenRepository
                .findByTenantIdAndBranchIdAndServiceIdAndStatusOrderByIssuedAtAsc(
                        tenantId,
                        branchId,
                        serviceId,
                        "READY"
                );

        Token token = waitingTokens.stream()
                .filter(t -> !Boolean.TRUE.equals(t.getIsRoamLocked()))
                .min(Comparator
                        .comparingInt(Token::getEffectivePriorityScore)
                        .reversed()
                        .thenComparing(Token::getIssuedAt)
                        .thenComparing(Token::getId))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No eligible waiting tokens"
                ));

        String previousStatus = token.getStatus();
        token.setCounterId(counterId);
        token.setStatus("CALLED");
        token.setCalledAt(LocalDateTime.now());

        Token savedToken = tokenRepository.save(token);
        logTokenEvent(savedToken, "TOKEN_CALLED", previousStatus, "CALLED");
        return savedToken;
    }

    @Transactional
    public Token startService(Long tenantId, Long tokenId) {
        Token token = tokenRepository
                .findByTenantIdAndId(tenantId, tokenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Token not found"
                ));

        if (!"CALLED".equals(token.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only CALLED tokens can start service"
            );
        }

        String previousStatus = token.getStatus();
        token.setStatus("IN_SERVICE");
        token.setServiceStartedAt(LocalDateTime.now());

        Token savedToken = tokenRepository.save(token);
        logTokenEvent(savedToken, "SERVICE_STARTED", previousStatus, "IN_SERVICE");
        return savedToken;
    }

    @Transactional
    public Token completeService(Long tenantId, Long tokenId) {
        Token token = tokenRepository
                .findByTenantIdAndId(tenantId, tokenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Token not found"
                ));

        if (!"IN_SERVICE".equals(token.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only IN_SERVICE tokens can be completed"
            );
        }

        String previousStatus = token.getStatus();
        token.setStatus("COMPLETED");
        token.setCompletedAt(LocalDateTime.now());

        Token savedToken = tokenRepository.save(token);
        logTokenEvent(savedToken, "SERVICE_COMPLETED", previousStatus, "COMPLETED");
        return savedToken;
    }

    @Transactional(readOnly = true)
    public Token recoverTicket(
            Long tenantId,
            Long branchId,
            String tokenNumber,
            String recoveryPin) {

        if (tokenNumber == null
                || tokenNumber.isBlank()
                || recoveryPin == null
                || !recoveryPin.matches("[0-9]{4}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid recovery details"
            );
        }

        List<Token> matchingTokens = tokenRepository
                .findByTenantIdAndBranchIdAndTokenNumberAndRecoveryPin(
                        tenantId,
                        branchId,
                        tokenNumber.trim().toUpperCase(),
                        recoveryPin
                );

        if (matchingTokens.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Invalid token number or recovery PIN"
            );
        }

        if (matchingTokens.size() > 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Multiple matching tickets found"
            );
        }

        return matchingTokens.get(0);
    }
}
