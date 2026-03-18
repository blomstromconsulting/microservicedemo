package com.example.demosystem.serviceb.grpc;

import com.example.demosystem.grpc.order.CreateOrderRequest;
import com.example.demosystem.grpc.order.DeleteOrderRequest;
import com.example.demosystem.grpc.order.ListOrdersRequest;
import com.example.demosystem.grpc.order.OrderServiceGrpc;
import com.example.demosystem.serviceb.support.PostgresTestResource;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class OrderGrpcServiceTest {

    @BeforeAll
    static void requireDocker() {
        Assumptions.assumeTrue(PostgresTestResource.isDockerAvailable(), PostgresTestResource.skipReason());
    }

    @Inject
    GrpcServerLifecycle grpcServerLifecycle;

    private ManagedChannel channel;

    @AfterEach
    void tearDown() {
        if (channel != null) {
            channel.shutdownNow();
        }
    }

    @Test
    void shouldCreateListAndDeleteOrdersOverGrpc() {
        channel = ManagedChannelBuilder.forAddress("localhost", grpcServerLifecycle.port()).usePlaintext().build();
        OrderServiceGrpc.OrderServiceBlockingStub stub = OrderServiceGrpc.newBlockingStub(channel);

        var created = stub.createOrder(CreateOrderRequest.newBuilder()
                .setCustomerName("Dora")
                .setProductName("Laptop Stand")
                .setQuantity(1)
                .build());

        assertTrue(created.getId() > 0);
        assertEquals("Dora", created.getCustomerName());

        var orders = stub.listOrders(ListOrdersRequest.newBuilder().build());
        assertTrue(orders.getOrdersList().stream().anyMatch(order -> order.getId() == created.getId()));

        var deleted = stub.deleteOrder(DeleteOrderRequest.newBuilder().setId(created.getId()).build());
        assertEquals(created.getId(), deleted.getId());
    }
}
