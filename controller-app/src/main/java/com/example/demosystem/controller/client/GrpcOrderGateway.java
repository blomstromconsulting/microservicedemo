package com.example.demosystem.controller.client;

import com.example.demosystem.controller.api.CreateOrderRequest;
import com.example.demosystem.controller.api.OrderGateway;
import com.example.demosystem.controller.api.OrderResponse;
import com.example.demosystem.grpc.order.CreateOrderRequest.Builder;
import com.example.demosystem.grpc.order.DeleteOrderRequest;
import com.example.demosystem.grpc.order.ListOrdersReply;
import com.example.demosystem.grpc.order.ListOrdersRequest;
import com.example.demosystem.grpc.order.OrderReply;
import com.example.demosystem.grpc.order.OrderServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.List;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class GrpcOrderGateway implements OrderGateway {

    private final ManagedChannel channel;
    private final OrderServiceGrpc.OrderServiceBlockingStub blockingStub;

    public GrpcOrderGateway(
            @ConfigProperty(name = "clients.service-b.host") String host,
            @ConfigProperty(name = "clients.service-b.grpc-port") int port
    ) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.blockingStub = OrderServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public List<OrderResponse> listOrders() {
        try {
            ListOrdersReply reply = blockingStub.listOrders(ListOrdersRequest.newBuilder().build());
            return reply.getOrdersList().stream().map(this::mapOrder).toList();
        } catch (StatusRuntimeException exception) {
            throw GrpcStatusMapper.map(exception, "Order service is temporarily unavailable");
        }
    }

    @Override
    public OrderResponse createOrder(CreateOrderRequest request) {
        try {
            Builder grpcRequest = com.example.demosystem.grpc.order.CreateOrderRequest.newBuilder()
                    .setCustomerName(request.customerName())
                    .setProductName(request.productName())
                    .setQuantity(request.quantity());
            return mapOrder(blockingStub.createOrder(grpcRequest.build()));
        } catch (StatusRuntimeException exception) {
            throw GrpcStatusMapper.map(exception, "Order service is temporarily unavailable");
        }
    }

    @Override
    public void deleteOrder(long id) {
        try {
            blockingStub.deleteOrder(DeleteOrderRequest.newBuilder().setId(id).build());
        } catch (StatusRuntimeException exception) {
            throw GrpcStatusMapper.map(exception, "Order service is temporarily unavailable");
        }
    }

    private OrderResponse mapOrder(OrderReply reply) {
        return new OrderResponse(
                reply.getId(),
                reply.getCustomerName(),
                reply.getProductName(),
                reply.getQuantity(),
                reply.getCreatedAt()
        );
    }

    @PreDestroy
    void shutdown() throws InterruptedException {
        channel.shutdown();
        channel.awaitTermination(5, TimeUnit.SECONDS);
    }
}
