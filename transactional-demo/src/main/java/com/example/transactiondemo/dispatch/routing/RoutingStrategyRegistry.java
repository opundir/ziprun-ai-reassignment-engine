package com.example.transactiondemo.dispatch.routing;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class RoutingStrategyRegistry {

    private final Map<String, RoutingStrategy> strategies;
    private volatile String activeStrategyName;

    public RoutingStrategyRegistry(List<RoutingStrategy> strategies,
                                   @Value("${routing.strategy:rule-based}") String activeStrategyName) {
        this.strategies = new ConcurrentHashMap<>(strategies.stream()
                .collect(Collectors.toMap(RoutingStrategy::name, Function.identity())));
        this.activeStrategyName = activeStrategyName;
    }

    public RoutingStrategy activeStrategy() {
        RoutingStrategy strategy = strategies.get(activeStrategyName);
        if (strategy == null) {
            throw new IllegalStateException("Unknown routing strategy: " + activeStrategyName);
        }
        return strategy;
    }

    public String activeStrategyName() {
        return activeStrategyName;
    }

    public void switchTo(String strategyName) {
        if (!strategies.containsKey(strategyName)) {
            throw new IllegalArgumentException("Unknown routing strategy: " + strategyName);
        }
        this.activeStrategyName = strategyName;
    }
}
