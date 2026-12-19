package com.queuewise.dto.analytics;

public record FeedbackSubmitRequest(
        Long tokenId,
        Integer rating,
        Integer waitSatisfaction,
        String comments
) {}
