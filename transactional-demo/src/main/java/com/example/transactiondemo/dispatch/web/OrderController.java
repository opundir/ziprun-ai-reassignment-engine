package com.example.transactiondemo.dispatch.web;

import com.example.transactiondemo.dispatch.domain.OrderStatus;
import com.example.transactiondemo.dispatch.dto.CreateOrderRequest;
import com.example.transactiondemo.dispatch.dto.OrderResponse;
import com.example.transactiondemo.dispatch.dto.SuggestionResponse;
import com.example.transactiondemo.dispatch.service.DispatchService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrderController {

    private final DispatchService dispatchService;

    public OrderController(DispatchService dispatchService) {
        this.dispatchService = dispatchService;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return dispatchService.createOrder(request);
    }

    @GetMapping("/orders")
    public List<OrderResponse> listOrders(@RequestParam(required = false) OrderStatus status) {
        return dispatchService.listOrders(status);
    }

    @PostMapping("/orders/{id}/suggest")
    public SuggestionResponse suggestAgent(@PathVariable String id) {
        return dispatchService.suggestAgent(id);
    }
}
