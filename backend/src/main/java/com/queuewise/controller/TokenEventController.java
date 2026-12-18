package com.queuewise.controller;

import com.queuewise.entity.TokenEvent;
import com.queuewise.service.TokenEventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/token-events")
public class TokenEventController {

    @Autowired
    private TokenEventService tokenEventService;

    @PostMapping("/insert")
    public TokenEvent insert(@RequestBody TokenEvent tokenEvent) {
        return tokenEventService.insert(tokenEvent);
    }

    @PostMapping("/insertmany")
    public List<TokenEvent> insertmany(@RequestBody List<TokenEvent> tokenEvents) {
        return tokenEventService.insertmany(tokenEvents);
    }

    @GetMapping("/fetch")
    public List<TokenEvent> fetch() {
        return tokenEventService.fetch();
    }

    @GetMapping("/fetch/{id}")
    public TokenEvent fetchbyid(@PathVariable Long id) {
        return tokenEventService.fetchbyid(id);
    }
}
