package com.queuewise.controller;

import com.queuewise.entity.Token;
import com.queuewise.entity.WaitPrediction;
import com.queuewise.service.TokenService;
import com.queuewise.service.WaitPredictionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * DEVELOPER 3 - Public Token Endpoints (/api/public/tokens/*)
 * LINKING NOTE:
 *  - Expects tenantId & branchId (Dev 1), serviceId & serviceCode (Dev 2), customerId (Dev 4).
 *  - Seed customerId = 6 (Arjun Das) is free for testing new bookings.
 * FRONTEND LINK: Used by dev3-queue-tokens/api/tokenApi.js & predictionApi.js
 */
@RestController
@RequestMapping("/api/public/tokens")
public class TokenPublicController {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private WaitPredictionService waitPredictionService;

    @PostMapping("/book")
    public ResponseEntity<?> bookToken(@RequestBody Map<String, String> request) {
        try {
            Long tenantId = Long.valueOf(request.get("tenantId"));
            Long branchId = Long.valueOf(request.get("branchId"));
            Long serviceId = Long.valueOf(request.get("serviceId"));
            Long customerId = Long.valueOf(request.get("customerId"));

            String serviceCode = request.get("serviceCode");
            if (serviceCode != null) serviceCode = serviceCode.trim().toUpperCase();
            String source = request.getOrDefault("source", "ONLINE");

            if (serviceCode == null || !serviceCode.matches("[A-Z0-9]{1,12}")) {
                throw new IllegalArgumentException("Invalid service code");
            }

            Token token = tokenService.issueToken(
                    tenantId,
                    branchId,
                    serviceId,
                    customerId,
                    serviceCode,
                    source
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(token);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(
                    Map.of(
                            "success", false,
                            "message", e.getMessage() != null ? e.getMessage() : "Invalid booking details"
                    )
            );
        }
    }

    @PostMapping("/{id}/arrive")
    public ResponseEntity<Token> checkInToken(
            @PathVariable("id") Long tokenId,
            @RequestParam("tenantId") Long tenantId) {

        Token token = tokenService.checkInToken(tenantId, tokenId);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/recover")
    public ResponseEntity<Token> recoverTicket(@RequestBody Map<String, String> request) {
        Long tenantId;
        Long branchId;

        try {
            tenantId = Long.valueOf(request.get("tenantId"));
            branchId = Long.valueOf(request.get("branchId"));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid tenant or branch ID");
        }

        String tokenNumber = request.get("tokenNumber");
        String recoveryPin = request.get("recoveryPin");

        Token token = tokenService.recoverTicket(tenantId, branchId, tokenNumber, recoveryPin);
        return ResponseEntity.ok(token);
    }

    @PostMapping("/{id}/eta")
    public ResponseEntity<WaitPrediction> calculateETA(
            @PathVariable("id") Long tokenId,
            @RequestParam("tenantId") Long tenantId) {

        WaitPrediction prediction = waitPredictionService.calculateWaitTime(tenantId, tokenId);
        return ResponseEntity.ok(prediction);
    }
}
