package com.queuewise.repository;

import com.queuewise.entity.TokenEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TokenEventRepository extends JpaRepository<TokenEvent, Long> {
}
