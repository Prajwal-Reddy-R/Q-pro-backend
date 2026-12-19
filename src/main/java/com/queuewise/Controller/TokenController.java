
package com.queuewise.Controller;

import com.queuewise.Entity.Token;
import com.queuewise.Service.TokenService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/token")
public class TokenController {

    @Autowired
    private TokenService tokenService;

    // Fetch all tokens
    @GetMapping("/fetch")
    public List<Token> fetchAll() {
        return tokenService.fetchAll();
    }

    // Fetch token by ID
    @GetMapping("/fetchbyid/{id}")
    public Token fetchById(@PathVariable Long id) {
        return tokenService.fetchById(id);
    }
}
