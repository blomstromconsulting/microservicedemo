package com.example.demosystem.serviceb.service;

public record CreateOrderCommand(
        String customerName,
        String productName,
        int quantity
) {
    public void validate() {
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("customerName is required");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("productName is required");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("quantity must be at least 1");
        }
    }
}
