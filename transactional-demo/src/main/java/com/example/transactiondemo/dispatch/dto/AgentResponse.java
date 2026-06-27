package com.example.transactiondemo.dispatch.dto;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.AgentStatus;

public record AgentResponse(
        String id,
        String name,
        int activeOrderCount,
        AgentStatus status,
        String currentZone,
        int capacity
) {
    public static AgentResponse from(Agent agent) {
        return new AgentResponse(
                agent.getId(),
                agent.getName(),
                agent.getActiveOrderCount(),
                agent.getStatus(),
                agent.getCurrentZone(),
                agent.getCapacity()
        );
    }
}
