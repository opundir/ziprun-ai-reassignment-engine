package com.example.transactiondemo.dispatch.routing;

import com.example.transactiondemo.dispatch.domain.Agent;
import com.example.transactiondemo.dispatch.domain.Order;

import java.util.List;

public interface RoutingStrategy {

    String name();

    RoutingRecommendation recommend(Order order, List<Agent> availableAgents, RoutingContext context);
}
