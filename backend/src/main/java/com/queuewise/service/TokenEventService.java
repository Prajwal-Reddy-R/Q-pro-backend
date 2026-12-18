package com.queuewise.service;

import com.queuewise.entity.TokenEvent;
import com.queuewise.repository.TokenEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TokenEventService {

    @Autowired
    private TokenEventRepository tokenEventRepository;

    public TokenEvent insert(TokenEvent tokenEvent) {
        return tokenEventRepository.save(tokenEvent);
    }

    public List<TokenEvent> insertmany(List<TokenEvent> tokenEvents) {
        return tokenEventRepository.saveAll(tokenEvents);
    }

    public List<TokenEvent> fetch() {
        return tokenEventRepository.findAll();
    }

    public TokenEvent fetchbyid(Long id) {
        return tokenEventRepository.findById(id).orElse(null);
    }
}
