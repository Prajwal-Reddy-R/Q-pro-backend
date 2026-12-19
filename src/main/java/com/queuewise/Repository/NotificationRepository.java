package com.queuewise.Repository;

import com.queuewise.Entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Fetch notifications for a customer
    List<Notification> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Fetch notifications for a token
    List<Notification> findByTokenId(Long tokenId);
}