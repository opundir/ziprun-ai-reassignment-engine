package com.example.transactiondemo.dispatch.repository;

import com.example.transactiondemo.dispatch.domain.ReassignmentSuggestion;
import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.domain.TriggerReason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReassignmentSuggestionRepository extends JpaRepository<ReassignmentSuggestion, Long> {

    List<ReassignmentSuggestion> findByStatus(SuggestionStatus status);

    List<ReassignmentSuggestion> findByRecommendedAgentIdAndStatus(String recommendedAgentId, SuggestionStatus status);

    List<ReassignmentSuggestion> findByOrderAssignedAgentIdAndStatusAndTriggerReason(
            String assignedAgentId,
            SuggestionStatus status,
            TriggerReason triggerReason
    );

    boolean existsByOrderIdAndStatusAndTriggerReason(String orderId, SuggestionStatus status, TriggerReason triggerReason);
}
