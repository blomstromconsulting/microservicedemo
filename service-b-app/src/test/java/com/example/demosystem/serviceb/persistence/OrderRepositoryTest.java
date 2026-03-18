package com.example.demosystem.serviceb.persistence;

import com.example.demosystem.serviceb.service.CreateOrderCommand;
import com.example.demosystem.serviceb.service.DatabaseBootstrapManager;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assumptions;
import com.example.demosystem.serviceb.support.PostgresTestResource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class OrderRepositoryTest {

    @BeforeAll
    static void requireDocker() {
        Assumptions.assumeTrue(PostgresTestResource.isDockerAvailable(), PostgresTestResource.skipReason());
    }

    @Inject
    OrderRepository orderRepository;

    @Inject
    DatabaseBootstrapManager databaseBootstrapManager;

    @BeforeEach
    void prepareSchema() {
        databaseBootstrapManager.ensureReady();
    }

    @Test
    void shouldLoadSeedDataFromFlyway() throws Exception {
        var orders = orderRepository.listAll();

        assertFalse(orders.isEmpty());
        assertEquals("Alice", orders.getFirst().customerName());
    }

    @Test
    void shouldCreateAndDeleteOrder() throws Exception {
        var order = orderRepository.create(new CreateOrderCommand("Charlie", "Mouse", 3));

        assertTrue(order.id() > 0);
        assertTrue(orderRepository.deleteById(order.id()));
    }
}
