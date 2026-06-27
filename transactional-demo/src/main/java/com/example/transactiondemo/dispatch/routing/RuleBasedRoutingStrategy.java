package com.example.transactiondemo.dispatch.routing;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Component
public class RuleBasedRoutingStrategy implements RoutingStrategy {

    @Override
    public String name() {
        return "rule-based";
    }

    @Override
    public RoutingRecommendation recommend(Order order, List<Agent> availableAgents, RoutingContext context) {
        Agent selectedAgent = availableAgents.stream()
                .min(Comparator.comparingInt(Agent::getActiveOrderCount).thenComparing(Agent::getId))
                .orElseThrow(() -> new NoAvailableAgentException("No available agents for order: " + order.getId()));

        String reasoning = "Rule-based recommendation: selected " + selectedAgent.getName()
                + " because they are available and have the lowest active order count ("
                + selectedAgent.getActiveOrderCount() + ").";

        return new RoutingRecommendation(selectedAgent, new BigDecimal("0.70"), reasoning);
    }
}
