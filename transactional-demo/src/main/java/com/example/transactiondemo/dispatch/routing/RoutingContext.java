package com.example.transactiondemo.dispatch.routing;

import com.example.transactiondemo.dispatch.domain.TriggerReason;

public record RoutingContext(
        TriggerReason triggerReason,
        String offlineAgentId
) {
    public static RoutingContext initial() {
        return new RoutingContext(TriggerReason.INITIAL, null);
    }

    public static RoutingContext agentOffline(String offlineAgentId) {
        return new RoutingContext(TriggerReason.AGENT_OFFLINE, offlineAgentId);
    }
}
