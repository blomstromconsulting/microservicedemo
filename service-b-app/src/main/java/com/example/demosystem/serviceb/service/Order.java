package com.example.demosystem.serviceb.service;

import java.time.OffsetDateTime;

public record Order(
        long id,
        String customerName,
        String productName,
        int quantity,
        OffsetDateTime createdAt
) {
}
