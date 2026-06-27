package com.example.transactiondemo.dispatch.routing;

import com.example.transactiondemo.dispatch.domain.Agent;

import java.math.BigDecimal;

public record RoutingRecommendation(
        Agent recommendedAgent,
        BigDecimal confidenceScore,
        String reasoning
) {
}
