package com.example.transactiondemo.dispatch.routing;

import com.example.transactiondemo.dispatch.ai.LLMGateway;
import com.example.transactiondemo.dispatch.ai.LLMRecommendationResponse;
import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.Order;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
public class AiRoutingStrategy implements RoutingStrategy {

    private static final Logger log = LoggerFactory.getLogger(AiRoutingStrategy.class);

    private final LLMGateway llmGateway;
    private final ObjectMapper objectMapper;
    private final RuleBasedRoutingStrategy fallbackStrategy;

    public AiRoutingStrategy(LLMGateway llmGateway, ObjectMapper objectMapper, RuleBasedRoutingStrategy fallbackStrategy) {
        this.llmGateway = llmGateway;
        this.objectMapper = objectMapper;
        this.fallbackStrategy = fallbackStrategy;
    }

    @Override
    public String name() {
        return "ai";
    }

    @Override
    public RoutingRecommendation recommend(Order order, List<Agent> availableAgents, RoutingContext context) {
        try {
            String rawResponse = llmGateway.callLLM(buildPrompt(order, availableAgents, context));
            LLMRecommendationResponse parsedResponse = parseResponse(rawResponse);
            Agent recommendedAgent = validateAgent(parsedResponse.agentId(), availableAgents);
            BigDecimal confidence = validateConfidence(parsedResponse.confidence());

            return new RoutingRecommendation(
                    recommendedAgent,
                    confidence,
                    "AI recommendation: " + parsedResponse.reasoning()
            );
        } catch (RuntimeException ex) {
            log.warn("AI routing failed for order {}. Falling back to rule-based routing.", order.getId(), ex);
            RoutingRecommendation fallback = fallbackStrategy.recommend(order, availableAgents, context);
            return new RoutingRecommendation(
                    fallback.recommendedAgent(),
                    fallback.confidenceScore(),
                    fallback.reasoning() + " AI fallback reason: " + ex.getMessage()
            );
        }
    }

    private String buildPrompt(Order order, List<Agent> availableAgents, RoutingContext context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("""
                You are helping a delivery ops team reassign orders.
                Return only valid JSON with this exact schema:
                {"agentId":"AGT-002","confidence":0.85,"reasoning":"short ops-friendly explanation"}

                Situation:
                """);
        prompt.append("triggerReason=").append(context.triggerReason()).append('\n');
        if (context.offlineAgentId() != null) {
            prompt.append("offlineAgentId=").append(context.offlineAgentId()).append('\n');
            prompt.append("This is recovery mode after an assigned agent went offline.\n");
        } else {
            prompt.append("This is an initial/manual suggestion request.\n");
        }

        prompt.append("\nOrder:\n");
        prompt.append("id=").append(order.getId()).append('\n');
        prompt.append("description=").append(order.getDescription()).append('\n');
        prompt.append("status=").append(order.getStatus()).append('\n');
        prompt.append("zone=").append(order.getZone()).append('\n');
        prompt.append("weightClass=").append(order.getWeightClass()).append('\n');
        prompt.append("assignedAgentId=").append(order.getAssignedAgent().getId()).append('\n');

        prompt.append("\nAvailable agents:\n");
        for (Agent agent : availableAgents) {
            prompt.append("- id=").append(agent.getId())
                    .append(", name=").append(agent.getName())
                    .append(", status=").append(agent.getStatus())
                    .append(", activeOrderCount=").append(agent.getActiveOrderCount())
                    .append(", capacity=").append(agent.getCapacity())
                    .append(", currentZone=").append(agent.getCurrentZone())
                    .append('\n');
        }

        prompt.append("\nChoose one agentId from the available agents list. Do not invent agent IDs.");
        return prompt.toString();
    }

    private LLMRecommendationResponse parseResponse(String rawResponse) {
        String json = extractJson(rawResponse);
        try {
            return objectMapper.readValue(json, LLMRecommendationResponse.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("LLM returned unparseable JSON", ex);
        }
    }

    private String extractJson(String rawResponse) {
        int start = rawResponse.indexOf('{');
        int end = rawResponse.lastIndexOf('}');
        if (start < 0 || end < start) {
            throw new IllegalStateException("LLM response did not contain a JSON object");
        }
        return rawResponse.substring(start, end + 1);
    }

    private Agent validateAgent(String agentId, List<Agent> availableAgents) {
        if (agentId == null || agentId.isBlank()) {
            throw new IllegalStateException("LLM response did not include agentId");
        }

        Optional<Agent> match = availableAgents.stream()
                .filter(agent -> agent.getId().equals(agentId))
                .findFirst();

        return match.orElseThrow(() -> new IllegalStateException("LLM recommended unavailable or unknown agent: " + agentId));
    }

    private BigDecimal validateConfidence(BigDecimal confidence) {
        if (confidence == null) {
            throw new IllegalStateException("LLM response did not include confidence");
        }
        if (confidence.compareTo(BigDecimal.ZERO) < 0 || confidence.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalStateException("LLM confidence must be between 0 and 1");
        }
        return confidence;
    }
}
