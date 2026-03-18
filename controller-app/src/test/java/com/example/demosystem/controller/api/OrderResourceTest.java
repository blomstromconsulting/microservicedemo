package com.example.demosystem.controller.api;

import com.example.demosystem.controller.error.ServiceUnavailableException;
import com.example.demosystem.controller.client.GrpcOrderGateway;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;

@QuarkusTest
class OrderResourceTest {

    private GrpcOrderGateway orderGateway;

    @BeforeEach
    void setUp() {
        orderGateway = Mockito.mock(GrpcOrderGateway.class);
        QuarkusMock.installMockForType(orderGateway, GrpcOrderGateway.class);
    }

    @Test
    void shouldListOrders() {
        when(orderGateway.listOrders()).thenReturn(List.of(
                new OrderResponse(1L, "Alice", "Keyboard", 2, "2026-03-16T10:15:30Z")
        ));

        given()
                .when().get("/api/orders")
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].customerName", equalTo("Alice"));
    }

    @Test
    void shouldReturn503WhenOrderServiceIsUnavailable() {
        when(orderGateway.listOrders()).thenThrow(new ServiceUnavailableException("Order service is temporarily unavailable"));

        given()
                .when().get("/api/orders")
                .then()
                .statusCode(503)
                .body("code", equalTo("SERVICE_UNAVAILABLE"))
                .body("message", equalTo("Order service is temporarily unavailable"));
    }

    @Test
    void shouldValidateCreateOrderPayload() {
        given()
                .contentType("application/json")
                .body("""
                        {
                          "customerName": "",
                          "productName": "Keyboard",
                          "quantity": 0
                        }
                        """)
                .when().post("/api/orders")
                .then()
                .statusCode(400);
    }
}
