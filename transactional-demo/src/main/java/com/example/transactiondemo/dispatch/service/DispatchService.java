package com.example.transactiondemo.dispatch.service;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.AgentStatus;
import com.example.transactiondemo.dispatch.domain.Order;
import com.example.transactiondemo.dispatch.domain.OrderStatus;
import com.example.transactiondemo.dispatch.domain.ReassignmentSuggestion;
import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.dto.AgentResponse;
import com.example.transactiondemo.dispatch.dto.CreateOrderRequest;
import com.example.transactiondemo.dispatch.dto.OrderResponse;
import com.example.transactiondemo.dispatch.dto.SuggestionResponse;
import com.example.transactiondemo.dispatch.repository.AgentRepository;
import com.example.transactiondemo.dispatch.repository.OrderRepository;
import com.example.transactiondemo.dispatch.repository.ReassignmentSuggestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class DispatchService {

    private final AgentRepository agentRepository;
    private final OrderRepository orderRepository;
    private final ReassignmentSuggestionRepository suggestionRepository;

    public DispatchService(AgentRepository agentRepository, OrderRepository orderRepository,
                           ReassignmentSuggestionRepository suggestionRepository) {
        this.agentRepository = agentRepository;
        this.orderRepository = orderRepository;
        this.suggestionRepository = suggestionRepository;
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
        agent.setStatus(status);
        return AgentResponse.from(agent);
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
