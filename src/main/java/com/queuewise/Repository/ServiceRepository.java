package com.queuewise.Repository;

import com.queuewise.Entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository
        extends JpaRepository<ServiceEntity, Long> {
}