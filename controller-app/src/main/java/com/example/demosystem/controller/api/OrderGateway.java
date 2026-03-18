package com.example.demosystem.controller.api;

import java.util.List;

public interface OrderGateway {

    List<OrderResponse> listOrders();

    OrderResponse createOrder(CreateOrderRequest request);

    void deleteOrder(long id);
}
