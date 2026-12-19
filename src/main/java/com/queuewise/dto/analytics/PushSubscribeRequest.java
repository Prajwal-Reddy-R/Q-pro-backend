package com.queuewise.dto.analytics;

public record PushSubscribeRequest(
        Long tokenId,
        String endpoint,
        String p256dh,
        String auth
) {
}