package com.example.transactiondemo.dispatch.web;

import com.example.transactiondemo.dispatch.dto.AgentResponse;
import com.example.transactiondemo.dispatch.dto.UpdateAgentStatusRequest;
import com.example.transactiondemo.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class AgentController {

    private final DispatchService dispatchService;

    public AgentController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @GetMapping("/agents")
    public List<AgentResponse> listAgents() {
        return dispatchService.listAgents();
    }

    @PatchMapping("/agents/{id}/status")
    public AgentResponse updateAgentStatus(@PathVariable String id,
                                           @Valid @RequestBody UpdateAgentStatusRequest request) {
        return dispatchService.updateAgentStatus(id, request.status());
    }
}
