package com.ujjwal.obs.service;

import com.ujjwal.obs.dto.order.OrderResponse;
import com.ujjwal.obs.dto.order.PlaceOrderRequest;

import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(PlaceOrderRequest request);
    OrderResponse getById(Long id);
    List<OrderResponse> getOrdersByUser(Long userId);
}
