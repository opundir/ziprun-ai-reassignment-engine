package com.example.transactiondemo.dispatch.repository;

import com.example.transactiondemo.dispatch.domain.Order;
import com.example.transactiondemo.dispatch.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, String> {

    List<Order> findByStatus(OrderStatus status);

    List<Order> findByAssignedAgentIdAndStatus(String assignedAgentId, OrderStatus status);

    List<Order> findByAssignedAgentIdAndStatusIn(String assignedAgentId, Collection<OrderStatus> statuses);
}
