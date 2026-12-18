package com.queuewise.repository;

import com.queuewise.entity.WaitPrediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WaitPredictionRepository extends JpaRepository<WaitPrediction, Long> {

    Optional<WaitPrediction> findTopByTenantIdAndTokenIdOrderByCalculatedAtDescIdDesc(
            Long tenantId,
            Long tokenId
    );
}
