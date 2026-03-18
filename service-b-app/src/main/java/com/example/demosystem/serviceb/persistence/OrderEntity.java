package com.example.demosystem.serviceb.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "customer_name", nullable = false, length = 120)
    public String customerName;

    @Column(name = "product_name", nullable = false, length = 120)
    public String productName;

    @Column(nullable = false)
    public int quantity;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt;
}
