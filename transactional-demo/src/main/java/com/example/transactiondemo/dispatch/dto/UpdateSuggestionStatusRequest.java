package com.example.transactiondemo.dispatch.dto;

import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateSuggestionStatusRequest(
        @NotNull(message = "Suggestion status is required")
        SuggestionStatus status
) {
}
