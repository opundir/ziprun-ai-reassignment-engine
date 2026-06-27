package com.example.transactiondemo.dispatch.ai;

import java.math.BigDecimal;

public record LLMRecommendationResponse(
        String agentId,
        BigDecimal confidence,
        String reasoning
) {
}
