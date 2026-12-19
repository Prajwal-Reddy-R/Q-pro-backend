
package com.queuewise.dto.analytics;

public record NotificationResponse(
        Long id,
        Long customerId,
        Long tokenId,
        String title,
        String message,
        String notificationType,
        Boolean isAcknowledged
) {
}
