package com.queuewise.Service;

import com.queuewise.Entity.Customer;
import com.queuewise.Entity.Notification;
import com.queuewise.Repository.CustomerRepository;
import com.queuewise.Repository.NotificationRepository;
import com.queuewise.dto.analytics.CustomerHistoryResponse;
import com.queuewise.dto.analytics.NotificationResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerHistoryService {

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    NotificationRepository notificationRepository;

    // Get customer history
    public CustomerHistoryResponse getCustomerHistory(Long customerId) {

        // Find customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        // Fetch customer's notifications
        List<Notification> notifications =
                notificationRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);

        // Convert Notification entities into NotificationResponse DTOs
        List<NotificationResponse> notificationResponses =
                notifications.stream()
                        .map(notification -> new NotificationResponse(
                                notification.getId(),
                                notification.getCustomerId(),
                                notification.getTokenId(),
                                notification.getTitle(),
                                notification.getMessage(),
                                notification.getType(),
                                notification.getIsAcknowledged()
                        ))
                        .toList();

        // Return customer history
        return new CustomerHistoryResponse(
                customer.getId(),
                customer.getFullName(),
                customer.getPhone(),
                customer.getEmail(),
                notificationResponses
        );
    }
}