package com.queuewise.repository;

import com.queuewise.entity.TokenReadinessCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenReadinessCheckRepository extends JpaRepository<TokenReadinessCheck, Long> {
}
