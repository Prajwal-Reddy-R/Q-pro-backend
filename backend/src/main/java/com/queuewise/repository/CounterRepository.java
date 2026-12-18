package com.queuewise.repository;

import com.queuewise.entity.Counter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CounterRepository extends JpaRepository<Counter, Long> {
    List<Counter> findByTenantIdAndBranchId(Long tenantId, Long branchId);
}
