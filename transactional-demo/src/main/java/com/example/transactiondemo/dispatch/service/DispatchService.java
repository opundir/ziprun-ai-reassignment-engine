package com.example.transactiondemo.dispatch.service;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.AgentStatus;
import com.example.transactiondemo.dispatch.domain.Order;
import com.example.transactiondemo.dispatch.domain.OrderStatus;
import com.example.transactiondemo.dispatch.domain.ReassignmentSuggestion;
import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.domain.TriggerReason;
import com.example.transactiondemo.dispatch.dto.AgentResponse;
import com.example.transactiondemo.dispatch.dto.CreateOrderRequest;
import com.example.transactiondemo.dispatch.dto.OrderResponse;
import com.example.transactiondemo.dispatch.dto.SuggestionResponse;
import com.example.transactiondemo.dispatch.event.AgentOfflineEvent;
import com.example.transactiondemo.dispatch.repository.AgentRepository;
import com.example.transactiondemo.dispatch.repository.OrderRepository;
import com.example.transactiondemo.dispatch.repository.ReassignmentSuggestionRepository;
import com.example.transactiondemo.dispatch.routing.RoutingContext;
import com.example.transactiondemo.dispatch.routing.RoutingRecommendation;
import com.example.transactiondemo.dispatch.routing.RoutingStrategyRegistry;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class DispatchService {

    private final AgentRepository agentRepository;
    private final OrderRepository orderRepository;
    private final ReassignmentSuggestionRepository suggestionRepository;
    private final RoutingStrategyRegistry routingStrategyRegistry;
    private final ApplicationEventPublisher eventPublisher;

    public DispatchService(AgentRepository agentRepository, OrderRepository orderRepository,
                           ReassignmentSuggestionRepository suggestionRepository,
                           RoutingStrategyRegistry routingStrategyRegistry,
                           ApplicationEventPublisher eventPublisher) {
        this.agentRepository = agentRepository;
        this.orderRepository = orderRepository;
        this.suggestionRepository = suggestionRepository;
        this.routingStrategyRegistry = routingStrategyRegistry;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public List<AgentResponse> listAgents() {
        return agentRepository.findAll()
                .stream()
                .map(AgentResponse::from)
                .toList();
    }

    @Transactional
    public AgentResponse updateAgentStatus(String agentId, AgentStatus status) {
        Agent agent = getAgent(agentId);
        AgentStatus previousStatus = agent.getStatus();
        agent.setStatus(status);
        if (previousStatus != AgentStatus.OFFLINE && status == AgentStatus.OFFLINE) {
            eventPublisher.publishEvent(new AgentOfflineEvent(agent.getId()));
        } else if (previousStatus == AgentStatus.OFFLINE && status != AgentStatus.OFFLINE) {
            closeOfflineSuggestionsForRecoveredAgent(agent.getId());
        }
        return AgentResponse.from(agent);
    }

    private void closeOfflineSuggestionsForRecoveredAgent(String agentId) {
        List<ReassignmentSuggestion> suggestions = suggestionRepository.findByOrderAssignedAgentIdAndStatusAndTriggerReason(
                agentId,
                SuggestionStatus.PENDING,
                TriggerReason.AGENT_OFFLINE
        );

        for (ReassignmentSuggestion suggestion : suggestions) {
            suggestion.reject();
            if (suggestion.getOrder().getStatus() == OrderStatus.REASSIGNMENT_PENDING) {
                suggestion.getOrder().markAssigned();
            }
        }
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (orderRepository.existsById(request.id())) {
            throw new InvalidDispatchOperationException("Order already exists: " + request.id());
        }

        Agent assignedAgent = getAgent(request.assignedAgentId());
        Order order = new Order(
                request.id(),
                request.description(),
                assignedAgent,
                OrderStatus.ASSIGNED,
                Instant.now(),
                request.zone(),
                request.weightClass(),
                request.slaDeadline()
        );

        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(OrderStatus status) {
        List<Order> orders = status == null ? orderRepository.findAll() : orderRepository.findByStatus(status);
        return orders.stream()
                .map(OrderResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SuggestionResponse> listSuggestions(SuggestionStatus status) {
        List<ReassignmentSuggestion> suggestions = status == null
                ? suggestionRepository.findAll()
                : suggestionRepository.findByStatus(status);
        return suggestions.stream()
                .map(SuggestionResponse::from)
                .toList();
    }

    @Transactional
    public SuggestionResponse suggestAgent(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new DispatchResourceNotFoundException("Order not found: " + orderId));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new InvalidDispatchOperationException("Delivered orders cannot be reassigned");
        }

        if (suggestionRepository.existsByOrderIdAndStatusAndTriggerReason(
                orderId,
                SuggestionStatus.PENDING,
                TriggerReason.INITIAL
        )) {
            throw new InvalidDispatchOperationException("A pending initial suggestion already exists for order: " + orderId);
        }

        List<Agent> availableAgents = agentRepository.findByStatus(AgentStatus.AVAILABLE)
                .stream()
                .filter(agent -> !agent.getId().equals(order.getAssignedAgent().getId()))
                .toList();

        RoutingRecommendation recommendation = routingStrategyRegistry.activeStrategy()
                .recommend(order, availableAgents, RoutingContext.initial());

        order.markReassignmentPending();

        ReassignmentSuggestion suggestion = new ReassignmentSuggestion(
                order,
                recommendation.recommendedAgent(),
                recommendation.confidenceScore(),
                recommendation.reasoning(),
                SuggestionStatus.PENDING,
                TriggerReason.INITIAL,
                Instant.now()
        );

        return SuggestionResponse.from(suggestionRepository.save(suggestion));
    }

    @Transactional
    public SuggestionResponse updateSuggestionStatus(Long suggestionId, SuggestionStatus status) {
        ReassignmentSuggestion suggestion = suggestionRepository.findById(suggestionId)
                .orElseThrow(() -> new DispatchResourceNotFoundException("Suggestion not found: " + suggestionId));

        if (status == SuggestionStatus.PENDING) {
            throw new InvalidDispatchOperationException("Suggestion can only be accepted or rejected");
        }

        if (suggestion.getStatus() != SuggestionStatus.PENDING) {
            throw new InvalidDispatchOperationException("Suggestion is already " + suggestion.getStatus());
        }

        if (status == SuggestionStatus.ACCEPTED) {
            if (suggestion.getRecommendedAgent().getStatus() != AgentStatus.AVAILABLE) {
                throw new InvalidDispatchOperationException(
                        "Recommended agent is no longer available: " + suggestion.getRecommendedAgent().getId()
                );
            }
            suggestion.accept();
            suggestion.getOrder().reassignTo(suggestion.getRecommendedAgent());
        } else {
            suggestion.reject();
        }

        return SuggestionResponse.from(suggestion);
    }

    private Agent getAgent(String agentId) {
        return agentRepository.findById(agentId)
                .orElseThrow(() -> new DispatchResourceNotFoundException("Agent not found: " + agentId));
    }
}
