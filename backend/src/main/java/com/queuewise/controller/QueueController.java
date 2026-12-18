package com.queuewise.controller;

import com.queuewise.entity.Token;
import com.queuewise.repository.TokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DEVELOPER 3 - Live Queue Board Endpoint (/api/queue/branch/{branchId}/live)
 * LINKING NOTE: Uses tenantId & branchId from Dev 1.
 * FRONTEND LINK: Used by dev3-queue-tokens/api/queueApi.js (LiveQueueBoardPage & StaffConsolePage)
 */
@RestController
@RequestMapping("/api/queue")
public class QueueController {

    @Autowired
    private TokenRepository tokenRepository;

    @GetMapping("/branch/{branchId}/live")
    public ResponseEntity<?> getLiveQueue(
            @PathVariable("branchId") Long branchId,
            @RequestParam("tenantId") Long tenantId) {

        List<Token> tokens = tokenRepository
                .findByTenantIdAndBranchIdOrderByIssuedAtAsc(tenantId, branchId);

        long booked = tokens.stream().filter(t -> "BOOKED".equals(t.getStatus())).count();
        long ready = tokens.stream().filter(t -> "READY".equals(t.getStatus())).count();
        long called = tokens.stream().filter(t -> "CALLED".equals(t.getStatus())).count();
        long inService = tokens.stream().filter(t -> "IN_SERVICE".equals(t.getStatus())).count();
        long completed = tokens.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();

        List<Map<String, Object>> queue = tokens.stream()
                .map(token -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", token.getId());
                    item.put("tokenNumber", token.getTokenNumber());
                    item.put("serviceId", token.getServiceId());
                    item.put("status", token.getStatus());
                    item.put("counterId", token.getCounterId());
                    item.put("priorityTier", token.getPriorityTier());
                    item.put("source", token.getSource());
                    item.put("issuedAt", token.getIssuedAt());
                    return item;
                })
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("tenantId", tenantId);
        response.put("branchId", branchId);
        response.put("totalTokens", tokens.size());
        response.put("booked", booked);
        response.put("ready", ready);
        response.put("called", called);
        response.put("inService", inService);
        response.put("completed", completed);
        response.put("tokens", queue);

        return ResponseEntity.ok(response);
    }
}
