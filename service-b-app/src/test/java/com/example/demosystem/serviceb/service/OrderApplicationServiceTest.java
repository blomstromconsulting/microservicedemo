package com.example.demosystem.serviceb.service;

import com.example.demosystem.serviceb.persistence.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class OrderApplicationServiceTest {

    @Mock
    OrderRepository orderRepository;

    @Mock
    DatabaseBootstrapManager databaseBootstrapManager;

    @InjectMocks
    OrderApplicationService orderApplicationService;

    @Test
    void shouldRejectInvalidInput() {
        assertThrows(IllegalArgumentException.class, () ->
                orderApplicationService.createOrder(new CreateOrderCommand(" ", "Keyboard", 1)));
    }

    @Test
    void shouldTranslateSqlFailureToBackendUnavailable() throws Exception {
        doNothing().when(databaseBootstrapManager).ensureReady();
        doThrow(new SQLException("boom")).when(orderRepository).listAll();

        assertThrows(BackendUnavailableException.class, () -> orderApplicationService.listOrders());
    }
}
