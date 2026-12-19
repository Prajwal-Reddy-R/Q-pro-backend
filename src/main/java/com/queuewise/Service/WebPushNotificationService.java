package com.queuewise.Service;

import com.queuewise.Entity.Customer;
import com.queuewise.Entity.Notification;
import com.queuewise.Entity.Token;
import com.queuewise.Repository.CustomerRepository;
import com.queuewise.Repository.NotificationRepository;
import com.queuewise.Repository.TokenRepository;
import com.queuewise.dto.analytics.PushSubscribeRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WebPushNotificationService {

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    TokenRepository tokenRepository;

    @Autowired
    NotificationRepository notificationRepository;

    // Subscribe customer to Web Push notifications
    @Transactional
    public Customer subscribeToPush(PushSubscribeRequest request) {

        if (request == null || request.tokenId() == null) {
            throw new IllegalArgumentException("Token ID is required");
        }

        if (request.endpoint() == null || request.endpoint().isBlank()
                || request.p256dh() == null || request.p256dh().isBlank()
                || request.auth() == null || request.auth().isBlank()) {
            throw new IllegalArgumentException(
                    "Push endpoint, p256dh and auth are required");
        }

        Token token = tokenRepository.findById(request.tokenId())
                .orElseThrow(() ->
                        new RuntimeException("Token not found"));

        Customer customer = customerRepository.findById(token.getCustomerId())
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        customer.setPushEndpoint(request.endpoint());
        customer.setPushP256dh(request.p256dh());
        customer.setPushAuth(request.auth());

        return customerRepository.save(customer);
    }

    // Fetch notifications using token ID
    public List<Notification> getNotificationsByTokenId(Long tokenId) {

        if (!tokenRepository.existsById(tokenId)) {
            throw new RuntimeException("Token not found");
        }

        return notificationRepository.findByTokenId(tokenId);
    }

    // Acknowledge notification
    @Transactional
    public Notification acknowledgeNotification(Long notificationId) {

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        notification.setIsAcknowledged(true);
        notification.setAcknowledgedAt(LocalDateTime.now());

        return notificationRepository.save(notification);
    }
}