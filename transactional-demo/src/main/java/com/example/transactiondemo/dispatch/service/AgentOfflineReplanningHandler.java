package com.example.transactiondemo.dispatch.service;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.AgentStatus;
import com.example.transactiondemo.dispatch.domain.Order;
import com.example.transactiondemo.dispatch.domain.OrderStatus;
import com.example.transactiondemo.dispatch.domain.ReassignmentSuggestion;
import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.domain.TriggerReason;
import com.example.transactiondemo.dispatch.event.AgentOfflineEvent;
import com.example.transactiondemo.dispatch.repository.AgentRepository;
import com.example.transactiondemo.dispatch.repository.OrderRepository;
import com.example.transactiondemo.dispatch.repository.ReassignmentSuggestionRepository;
import com.example.transactiondemo.dispatch.routing.RoutingContext;
import com.example.transactiondemo.dispatch.routing.RoutingRecommendation;
import com.example.transactiondemo.dispatch.routing.RoutingStrategyRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.List;

@Component
public class AgentOfflineReplanningHandler {

    private static final Logger log = LoggerFactory.getLogger(AgentOfflineReplanningHandler.class);

    private final AgentRepository agentRepository;
    private final OrderRepository orderRepository;
    private final ReassignmentSuggestionRepository suggestionRepository;
    private final RoutingStrategyRegistry routingStrategyRegistry;

    public AgentOfflineReplanningHandler(AgentRepository agentRepository, OrderRepository orderRepository,
                                         ReassignmentSuggestionRepository suggestionRepository,
                                         RoutingStrategyRegistry routingStrategyRegistry) {
        this.agentRepository = agentRepository;
        this.orderRepository = orderRepository;
        this.suggestionRepository = suggestionRepository;
        this.routingStrategyRegistry = routingStrategyRegistry;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleAgentOffline(AgentOfflineEvent event) {
        rejectStaleSuggestionsRecommendedTo(event.agentId());

        List<Order> affectedOrders = orderRepository.findByAssignedAgentIdAndStatusIn(
                event.agentId(),
                List.of(OrderStatus.ASSIGNED, OrderStatus.REASSIGNMENT_PENDING)
        );
        if (affectedOrders.isEmpty()) {
            log.info("No active orders affected by offline agent {}", event.agentId());
            return;
        }

        for (Order order : affectedOrders) {
            createReplanSuggestion(order, event.agentId());
        }
    }

    private void rejectStaleSuggestionsRecommendedTo(String offlineAgentId) {
        List<ReassignmentSuggestion> staleSuggestions = suggestionRepository.findByRecommendedAgentIdAndStatus(
                offlineAgentId,
                SuggestionStatus.PENDING
        );

        for (ReassignmentSuggestion suggestion : staleSuggestions) {
            suggestion.reject();
            Order order = suggestion.getOrder();
            if (order.getStatus() == OrderStatus.REASSIGNMENT_PENDING
                    && order.getAssignedAgent().getStatus() == AgentStatus.OFFLINE) {
                createReplanSuggestion(order, order.getAssignedAgent().getId());
            }
        }
    }

    private void createReplanSuggestion(Order order, String offlineAgentId) {
        boolean duplicateExists = suggestionRepository.existsByOrderIdAndStatusAndTriggerReason(
                order.getId(),
                SuggestionStatus.PENDING,
                TriggerReason.AGENT_OFFLINE
        );
        if (duplicateExists) {
            log.info("Skipping duplicate re-plan suggestion for order {}", order.getId());
            return;
        }

        List<Agent> availableAgents = agentRepository.findByStatus(AgentStatus.AVAILABLE);
        RoutingRecommendation recommendation = routingStrategyRegistry.activeStrategy()
                .recommend(order, availableAgents, RoutingContext.agentOffline(offlineAgentId));

        order.markReassignmentPending();

        ReassignmentSuggestion suggestion = new ReassignmentSuggestion(
                order,
                recommendation.recommendedAgent(),
                recommendation.confidenceScore(),
                recommendation.reasoning(),
                SuggestionStatus.PENDING,
                TriggerReason.AGENT_OFFLINE,
                Instant.now()
        );
        suggestionRepository.save(suggestion);
    }
}
