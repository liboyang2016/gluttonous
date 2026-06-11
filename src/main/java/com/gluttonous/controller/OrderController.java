package com.gluttonous.controller;

import com.gluttonous.dto.CreateOrderRequest;
import com.gluttonous.dto.OrderResponse;
import com.gluttonous.model.User;
import com.gluttonous.service.AuthService;
import com.gluttonous.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final AuthService authService;
    private final OrderService orderService;

    public OrderController(AuthService authService, OrderService orderService) {
        this.authService = authService;
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        User user = authService.requireUser(authorization);
        return orderService.createOrder(user, request);
    }

    @GetMapping
    public List<OrderResponse> listOrders(@RequestHeader(value = "Authorization", required = false) String authorization) {
        User user = authService.requireUser(authorization);
        return orderService.listOrders(user);
    }
}
