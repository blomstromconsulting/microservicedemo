package com.example.demosystem.serviceb.persistence;

import com.example.demosystem.serviceb.service.CreateOrderCommand;
import com.example.demosystem.serviceb.service.Order;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class OrderRepository implements PanacheRepository<OrderEntity> {

    @Transactional
    public Order create(CreateOrderCommand command) {
        OrderEntity entity = new OrderEntity();
        entity.customerName = command.customerName().trim();
        entity.productName = command.productName().trim();
        entity.quantity = command.quantity();
        entity.createdAt = OffsetDateTime.now();
        persist(entity);
        flush();
        return toDomain(entity);
    }

    @Transactional
    public List<Order> listOrders() {
        return findAll(Sort.by("id"))
                .list()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean deleteOrderById(long id) {
        return deleteById(id);
    }

    private Order toDomain(OrderEntity entity) {
        return new Order(
                entity.id,
                entity.customerName,
                entity.productName,
                entity.quantity,
                entity.createdAt
        );
    }
}
