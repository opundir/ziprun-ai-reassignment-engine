package com.example.transactiondemo.dispatch.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record CreateOrderRequest(
        @NotBlank(message = "Order id is required")
        String id,

        @NotBlank(message = "Description is required")
        String description,

        @NotBlank(message = "Assigned agent id is required")
        String assignedAgentId,

        String zone,
        String weightClass,
        Instant slaDeadline
) {
}
