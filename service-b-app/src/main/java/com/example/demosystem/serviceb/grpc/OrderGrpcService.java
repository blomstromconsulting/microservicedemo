package com.example.demosystem.serviceb.grpc;

import com.example.demosystem.grpc.order.CreateOrderRequest;
import com.example.demosystem.grpc.order.DeleteOrderReply;
import com.example.demosystem.grpc.order.DeleteOrderRequest;
import com.example.demosystem.grpc.order.ListOrdersReply;
import com.example.demosystem.grpc.order.ListOrdersRequest;
import com.example.demosystem.grpc.order.OrderReply;
import com.example.demosystem.grpc.order.OrderServiceGrpc;
import com.example.demosystem.serviceb.service.BackendUnavailableException;
import com.example.demosystem.serviceb.service.CreateOrderCommand;
import com.example.demosystem.serviceb.service.Order;
import com.example.demosystem.serviceb.service.OrderApplicationService;
import com.example.demosystem.serviceb.service.OrderNotFoundException;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import jakarta.inject.Singleton;

import java.time.format.DateTimeFormatter;

@Singleton
public class OrderGrpcService extends OrderServiceGrpc.OrderServiceImplBase {

    private final OrderApplicationService orderApplicationService;

    public OrderGrpcService(OrderApplicationService orderApplicationService) {
        this.orderApplicationService = orderApplicationService;
    }

    @Override
    public void listOrders(ListOrdersRequest request, StreamObserver<ListOrdersReply> responseObserver) {
        try {
            ListOrdersReply reply = ListOrdersReply.newBuilder()
                    .addAllOrders(orderApplicationService.listOrders().stream().map(this::mapOrder).toList())
                    .build();
            responseObserver.onNext(reply);
            responseObserver.onCompleted();
        } catch (BackendUnavailableException exception) {
            responseObserver.onError(Status.UNAVAILABLE.withDescription(exception.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void createOrder(CreateOrderRequest request, StreamObserver<OrderReply> responseObserver) {
        try {
            Order order = orderApplicationService.createOrder(new CreateOrderCommand(
                    request.getCustomerName(),
                    request.getProductName(),
                    request.getQuantity()
            ));
            responseObserver.onNext(mapOrder(order));
            responseObserver.onCompleted();
        } catch (IllegalArgumentException exception) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(exception.getMessage()).asRuntimeException());
        } catch (BackendUnavailableException exception) {
            responseObserver.onError(Status.UNAVAILABLE.withDescription(exception.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteOrder(DeleteOrderRequest request, StreamObserver<DeleteOrderReply> responseObserver) {
        try {
            orderApplicationService.deleteOrder(request.getId());
            responseObserver.onNext(DeleteOrderReply.newBuilder().setId(request.getId()).build());
            responseObserver.onCompleted();
        } catch (OrderNotFoundException exception) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(exception.getMessage()).asRuntimeException());
        } catch (BackendUnavailableException exception) {
            responseObserver.onError(Status.UNAVAILABLE.withDescription(exception.getMessage()).asRuntimeException());
        }
    }

    private OrderReply mapOrder(Order order) {
        return OrderReply.newBuilder()
                .setId(order.id())
                .setCustomerName(order.customerName())
                .setProductName(order.productName())
                .setQuantity(order.quantity())
                .setCreatedAt(order.createdAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                .build();
    }
}
