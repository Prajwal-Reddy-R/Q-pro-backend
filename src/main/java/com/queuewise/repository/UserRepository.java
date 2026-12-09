package com.queuewise.repository;

import com.queuewise.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    List<User> findByTenant_Id(Long tenantId);
    List<User> findByBranch_Id(Long branchId);
}
