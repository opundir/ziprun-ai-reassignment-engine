package com.example.transactiondemo.dispatch.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "reassignment_suggestions")
public class ReassignmentSuggestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recommended_agent_id", nullable = false)
    private Agent recommendedAgent;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal confidenceScore;

    @Column(nullable = false, length = 2000)
    private String reasoning;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SuggestionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TriggerReason triggerReason;

    @Column(nullable = false)
    private Instant createdAt;

    @Version
    private Long version;

    protected ReassignmentSuggestion() {
    }

    public ReassignmentSuggestion(Order order, Agent recommendedAgent, BigDecimal confidenceScore, String reasoning,
                                  SuggestionStatus status, TriggerReason triggerReason, Instant createdAt) {
        this.order = order;
        this.recommendedAgent = recommendedAgent;
        this.confidenceScore = confidenceScore;
        this.reasoning = reasoning;
        this.status = status;
        this.triggerReason = triggerReason;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public Agent getRecommendedAgent() {
        return recommendedAgent;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public String getReasoning() {
        return reasoning;
    }

    public SuggestionStatus getStatus() {
        return status;
    }

    public TriggerReason getTriggerReason() {
        return triggerReason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Long getVersion() {
        return version;
    }

    public void accept() {
        this.status = SuggestionStatus.ACCEPTED;
    }

    public void reject() {
        this.status = SuggestionStatus.REJECTED;
    }
}
