package com.example.transactiondemo.dispatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "agents")
public class Agent {

    @Id
    @Column(length = 40)
    private String id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false)
    private int activeOrderCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AgentStatus status;

    @Column(length = 80)
    private String currentZone;

    @Column(nullable = false)
    private int capacity;

    @Version
    private Long version;

    protected Agent() {
    }

    public Agent(String id, String name, int activeOrderCount, AgentStatus status, String currentZone, int capacity) {
        this.id = id;
        this.name = name;
        this.activeOrderCount = activeOrderCount;
        this.status = status;
        this.currentZone = currentZone;
        this.capacity = capacity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getActiveOrderCount() {
        return activeOrderCount;
    }

    public AgentStatus getStatus() {
        return status;
    }

    public String getCurrentZone() {
        return currentZone;
    }

    public int getCapacity() {
        return capacity;
    }

    public Long getVersion() {
        return version;
    }

    public void setStatus(AgentStatus status) {
        this.status = status;
    }

    public void setActiveOrderCount(int activeOrderCount) {
        this.activeOrderCount = activeOrderCount;
    }
}
