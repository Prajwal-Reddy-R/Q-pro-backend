
package com.queuewise.Service;

import com.queuewise.Entity.Token;
import com.queuewise.Repository.TokenRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TokenService {

    @Autowired
    private TokenRepository tokenRepository;

    // Fetch all tokens
    public List<Token> fetchAll() {
        return tokenRepository.findAll();
    }

    // Fetch token by ID
    public Token fetchById(Long id) {
        return tokenRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Token not found with ID: " + id
                        )
                );
    }
}
