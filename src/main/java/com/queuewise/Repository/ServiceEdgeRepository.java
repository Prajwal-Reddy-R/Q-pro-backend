package com.queuewise.Repository;
import com.queuewise.Entity.ServiceEdge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceEdgeRepository
        extends JpaRepository<ServiceEdge, Long> {
}

