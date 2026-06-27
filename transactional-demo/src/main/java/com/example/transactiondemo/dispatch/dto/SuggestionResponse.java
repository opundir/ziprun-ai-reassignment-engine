package com.example.transactiondemo.dispatch.dto;

import com.example.transactiondemo.dispatch.domain.ReassignmentSuggestion;
import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.domain.TriggerReason;

import java.math.BigDecimal;
import java.time.Instant;

public record SuggestionResponse(
        Long id,
        OrderResponse order,
        AgentResponse recommendedAgent,
        BigDecimal confidenceScore,
        String reasoning,
        SuggestionStatus status,
        TriggerReason triggerReason,
        Instant createdAt
) {
    public static SuggestionResponse from(ReassignmentSuggestion suggestion) {
        return new SuggestionResponse(
                suggestion.getId(),
                OrderResponse.from(suggestion.getOrder()),
                AgentResponse.from(suggestion.getRecommendedAgent()),
                suggestion.getConfidenceScore(),
                suggestion.getReasoning(),
                suggestion.getStatus(),
                suggestion.getTriggerReason(),
                suggestion.getCreatedAt()
        );
    }
}
