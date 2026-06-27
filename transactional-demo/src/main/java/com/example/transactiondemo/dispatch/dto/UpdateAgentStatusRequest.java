package com.example.transactiondemo.dispatch.dto;

import com.example.transactiondemo.dispatch.domain.AgentStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateAgentStatusRequest(
        @NotNull(message = "Agent status is required")
        AgentStatus status
) {
}
