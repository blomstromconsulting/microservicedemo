package com.example.demosystem.controller.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank(message = "customerName is required")
        String customerName,
        @NotBlank(message = "productName is required")
        String productName,
        @Min(value = 1, message = "quantity must be at least 1")
        int quantity
) {
}
