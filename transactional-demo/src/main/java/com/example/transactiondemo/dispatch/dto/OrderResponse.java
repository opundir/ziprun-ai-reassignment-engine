package com.example.transactiondemo.dispatch.dto;

import com.example.transactiondemo.dispatch.domain.Order;
import com.example.transactiondemo.dispatch.domain.OrderStatus;

import java.time.Instant;

public record OrderResponse(
        String id,
        String description,
        AgentResponse assignedAgent,
        OrderStatus status,
        Instant createdAt,
        String zone,
        String weightClass,
        Instant slaDeadline
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getDescription(),
                AgentResponse.from(order.getAssignedAgent()),
                order.getStatus(),
                order.getCreatedAt(),
                order.getZone(),
                order.getWeightClass(),
                order.getSlaDeadline()
        );
    }
}
