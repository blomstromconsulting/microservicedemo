package com.example.demosystem.controller.api;

public record OrderResponse(
        long id,
        String customerName,
        String productName,
        int quantity,
        String createdAt
) {
}
