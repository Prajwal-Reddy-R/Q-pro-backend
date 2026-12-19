
package com.queuewise.Controller;

import com.queuewise.Entity.Feedback;
import com.queuewise.Entity.Notification;

import com.queuewise.Service.CustomerHistoryService;
import com.queuewise.Service.WebPushNotificationService;
import com.queuewise.Service.FeedbackService;

import com.queuewise.dto.analytics.CustomerHistoryResponse;
import com.queuewise.dto.analytics.FeedbackSubmitRequest;
import com.queuewise.dto.analytics.NotificationResponse;
import com.queuewise.dto.analytics.PushSubscribeRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CustomerAndNotificationController {

    @Autowired
    CustomerHistoryService customerHistoryService;

    @Autowired
    WebPushNotificationService webPushNotificationService;

    @Autowired
    FeedbackService feedbackService;

    // 1. Get customer history
    @GetMapping("/public/customers/history")
    public ResponseEntity<CustomerHistoryResponse> getCustomerHistory(
            @RequestParam Long customerId) {

        CustomerHistoryResponse response =
                customerHistoryService.getCustomerHistory(customerId);

        return ResponseEntity.ok(response);
    }

    // 2. Subscribe customer to Web Push notifications
    @PostMapping("/notifications/push-subscribe")
    public ResponseEntity<String> subscribeToPush(
            @RequestBody PushSubscribeRequest request) {

        webPushNotificationService.subscribeToPush(request);

        return ResponseEntity.ok("Push subscription saved successfully");
    }

    // 3. Get notifications by token ID
    @GetMapping("/notifications/token/{tokenId}")
    public ResponseEntity<List<NotificationResponse>> getNotificationsByTokenId(
            @PathVariable Long tokenId) {

        List<Notification> notifications =
                webPushNotificationService.getNotificationsByTokenId(tokenId);

        List<NotificationResponse> response = notifications.stream()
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

        return ResponseEntity.ok(response);
    }

    // 4. Acknowledge notification
    @PatchMapping("/notifications/{id}/ack")
    public ResponseEntity<NotificationResponse> acknowledgeNotification(
            @PathVariable Long id) {

        Notification notification =
                webPushNotificationService.acknowledgeNotification(id);

        NotificationResponse response = new NotificationResponse(
                notification.getId(),
                notification.getCustomerId(),
                notification.getTokenId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getType(),
                notification.getIsAcknowledged()
        );

        return ResponseEntity.ok(response);
    }

    // 5. Submit feedback for a token
    @PostMapping("/public/tokens/{id}/feedback")
    public ResponseEntity<Feedback> submitFeedback(
            @PathVariable Long id,
            @RequestBody FeedbackSubmitRequest request) {

        FeedbackSubmitRequest feedbackRequest =
                new FeedbackSubmitRequest(
                        id,
                        request.rating(),
                        request.waitSatisfaction(),
                        request.comments()
                );

        Feedback feedback =
                feedbackService.submitFeedback(feedbackRequest);

        return ResponseEntity.ok(feedback);
    }
}
