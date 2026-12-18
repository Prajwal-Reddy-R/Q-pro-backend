package com.queuewise.controller;

import com.queuewise.entity.TokenReadinessCheck;
import com.queuewise.service.TokenReadinessCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * DEVELOPER 2 - Document Readiness Check CRUD (/tokenreadiness/*)
 * LINKING NOTE: tokenId references Dev 3's tokens.id; serviceId references services.id.
 * FRONTEND LINK: Used by dev2-services-counters/api/readinessApi.js
 */
@RestController
@RequestMapping("/tokenreadiness")
public class TokenReadinessCheckController {

    @Autowired
    private TokenReadinessCheckService tokenReadinessCheckService;

    @PostMapping("/insert")
    public TokenReadinessCheck insert(@RequestBody TokenReadinessCheck check) {
        return tokenReadinessCheckService.insert(check);
    }

    @PostMapping("/insertmany")
    public List<TokenReadinessCheck> insertmany(@RequestBody List<TokenReadinessCheck> checks) {
        return tokenReadinessCheckService.insertmany(checks);
    }

    @GetMapping("/fetch/{id}")
    public TokenReadinessCheck fetch(@PathVariable Long id) {
        return tokenReadinessCheckService.fetch(id);
    }

    @GetMapping("/fetchall")
    public List<TokenReadinessCheck> fetchall() {
        return tokenReadinessCheckService.fetchall();
    }

    @PutMapping("/update/{id}")
    public TokenReadinessCheck update(@PathVariable Long id, @RequestBody TokenReadinessCheck check) {
        return tokenReadinessCheckService.update(id, check);
    }

    @DeleteMapping("/delete/{id}")
    public TokenReadinessCheck delete(@PathVariable Long id) {
        return tokenReadinessCheckService.delete(id);
    }
}
