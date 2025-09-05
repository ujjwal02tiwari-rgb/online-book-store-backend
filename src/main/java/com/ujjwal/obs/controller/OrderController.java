package com.ujjwal.obs.controller;

import com.ujjwal.obs.dto.order.OrderResponse;
import com.ujjwal.obs.dto.order.PlaceOrderRequest;
import com.ujjwal.obs.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@Valid @RequestBody PlaceOrderRequest req) {
        return orderService.placeOrder(req);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.getById(id);
    }

    @GetMapping("/user/{userId}")
    public List<OrderResponse> byUser(@PathVariable Long userId) {
        return orderService.getOrdersByUser(userId);
    }
}
