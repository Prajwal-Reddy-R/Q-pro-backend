package com.queuewise.repository;

import com.queuewise.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, Long> {

    List<Token> findByTenantIdAndBranchIdOrderByIssuedAtAsc(
            Long tenantId,
            Long branchId
    );

    List<Token> findByTenantIdAndBranchIdAndServiceIdAndStatusOrderByIssuedAtAsc(
            Long tenantId,
            Long branchId,
            Long serviceId,
            String status
    );

    Optional<Token> findByTenantIdAndId(
            Long tenantId,
            Long id
    );

    List<Token> findByTenantIdAndBranchIdAndTokenNumberAndRecoveryPin(
            Long tenantId,
            Long branchId,
            String tokenNumber,
            String recoveryPin
    );

    long countByTenantIdAndBranchIdAndServiceIdAndStatus(
            Long tenantId,
            Long branchId,
            Long serviceId,
            String status
    );

    Optional<Token> findByTenantIdAndClientSyncId(
            Long tenantId,
            String clientSyncId
    );
}
