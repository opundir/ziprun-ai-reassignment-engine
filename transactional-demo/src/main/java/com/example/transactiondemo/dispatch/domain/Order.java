package com.example.transactiondemo.dispatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.time.Instant;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 240)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_agent_id", nullable = false)
    private Agent assignedAgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrderStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(length = 80)
    private String zone;

    @Column(length = 40)
    private String weightClass;

    private Instant slaDeadline;

    @Version
    private Long version;

    protected Order() {
    }

    public Order(String id, String description, Agent assignedAgent, OrderStatus status, Instant createdAt,
                 String zone, String weightClass, Instant slaDeadline) {
        this.id = id;
        this.description = description;
        this.assignedAgent = assignedAgent;
        this.status = status;
        this.createdAt = createdAt;
        this.zone = zone;
        this.weightClass = weightClass;
        this.slaDeadline = slaDeadline;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Agent getAssignedAgent() {
        return assignedAgent;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getZone() {
        return zone;
    }

    public String getWeightClass() {
        return weightClass;
    }

    public Instant getSlaDeadline() {
        return slaDeadline;
    }

    public Long getVersion() {
        return version;
    }

    public void markReassignmentPending() {
        this.status = OrderStatus.REASSIGNMENT_PENDING;
    }

    public void markAssigned() {
        this.status = OrderStatus.ASSIGNED;
    }

    public void reassignTo(Agent agent) {
        this.assignedAgent = agent;
        this.status = OrderStatus.REASSIGNED;
    }
}
