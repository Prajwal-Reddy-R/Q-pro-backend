package com.queuewise.dto.analytics;

import java.util.List;

public record CustomerHistoryResponse(
        Long customerId,
        String customerName,
        String phoneNumber,
        String email,
        List<NotificationResponse> notifications
) {
}