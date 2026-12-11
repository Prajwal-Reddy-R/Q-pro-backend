package com.queuewise.Repository;

import com.queuewise.Entity.TokenReadinessCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenReadinessCheckRepository
        extends JpaRepository<TokenReadinessCheck, Long> {
}