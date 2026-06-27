package com.example.transactiondemo.dispatch.web;

import com.example.transactiondemo.dispatch.domain.SuggestionStatus;
import com.example.transactiondemo.dispatch.dto.SuggestionResponse;
import com.example.transactiondemo.dispatch.dto.UpdateSuggestionStatusRequest;
import com.example.transactiondemo.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class SuggestionController {

    private final DispatchService dispatchService;

    public SuggestionController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @GetMapping("/suggestions")
    public List<SuggestionResponse> listSuggestions(@RequestParam(required = false) SuggestionStatus status) {
        return dispatchService.listSuggestions(status);
    }

    @PatchMapping("/suggestions/{id}")
    public SuggestionResponse updateSuggestionStatus(@PathVariable Long id,
                                                     @Valid @RequestBody UpdateSuggestionStatusRequest request) {
        return dispatchService.updateSuggestionStatus(id, request.status());
    }
}
