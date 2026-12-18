package com.queuewise.controller;

import com.queuewise.entity.Token;
import com.queuewise.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tokens")
public class TokenController {

    @Autowired
    private TokenService tokenService;

    @PostMapping("/insert")
    public Token insert(@RequestBody Token token) {
        return tokenService.insert(token);
    }

    @PostMapping("/insertmany")
    public List<Token> insertmany(@RequestBody List<Token> tokens) {
        return tokenService.insertmany(tokens);
    }

    @GetMapping("/fetch")
    public List<Token> fetch() {
        return tokenService.fetch();
    }

    @GetMapping("/fetch/{id}")
    public Token fetchbyid(@PathVariable Long id) {
        return tokenService.fetchbyid(id);
    }

    @PutMapping("/update/{id}")
    public Token update(@PathVariable Long id, @RequestBody Token t) {
        return tokenService.update(id, t);
    }

    @DeleteMapping("/delete/{id}")
    public String deletebyid(@PathVariable Long id) {
        return tokenService.deletebyid(id);
    }
}
