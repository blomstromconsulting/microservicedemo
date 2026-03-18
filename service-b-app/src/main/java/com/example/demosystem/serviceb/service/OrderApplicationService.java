package com.example.demosystem.serviceb.service;

import com.example.demosystem.serviceb.persistence.OrderRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class OrderApplicationService {

    private static final String TEMPORARY_OUTAGE_MESSAGE = "Order service database is temporarily unavailable";

    private final OrderRepository orderRepository;
    private final DatabaseBootstrapManager databaseBootstrapManager;

    public OrderApplicationService(OrderRepository orderRepository, DatabaseBootstrapManager databaseBootstrapManager) {
        this.orderRepository = orderRepository;
        this.databaseBootstrapManager = databaseBootstrapManager;
    }

    public List<Order> listOrders() {
        databaseBootstrapManager.ensureReady();
        try {
            return orderRepository.listOrders();
        } catch (RuntimeException exception) {
            databaseBootstrapManager.markUnavailable();
            throw new BackendUnavailableException(TEMPORARY_OUTAGE_MESSAGE, exception);
        }
    }

    public Order createOrder(CreateOrderCommand command) {
        command.validate();
        databaseBootstrapManager.ensureReady();
        try {
            return orderRepository.create(command);
        } catch (RuntimeException exception) {
            databaseBootstrapManager.markUnavailable();
            throw new BackendUnavailableException(TEMPORARY_OUTAGE_MESSAGE, exception);
        }
    }

    public void deleteOrder(long id) {
        databaseBootstrapManager.ensureReady();
        try {
            boolean deleted = orderRepository.deleteOrderById(id);
            if (!deleted) {
                throw new OrderNotFoundException(id);
            }
        } catch (RuntimeException exception) {
            databaseBootstrapManager.markUnavailable();
            throw new BackendUnavailableException(TEMPORARY_OUTAGE_MESSAGE, exception);
        }
    }
}
