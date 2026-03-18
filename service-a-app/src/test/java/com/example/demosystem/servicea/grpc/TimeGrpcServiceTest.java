package com.example.demosystem.servicea.grpc;

import com.example.demosystem.grpc.time.TimeRequest;
import com.example.demosystem.grpc.time.TimeServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
class TimeGrpcServiceTest {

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
    void shouldReturnCurrentTimeOverGrpc() {
        channel = ManagedChannelBuilder.forAddress("localhost", grpcServerLifecycle.port()).usePlaintext().build();
        TimeServiceGrpc.TimeServiceBlockingStub stub = TimeServiceGrpc.newBlockingStub(channel);

        var reply = stub.getCurrentTime(TimeRequest.newBuilder().build());

        assertNotNull(reply);
        assertFalse(reply.getZoneId().isBlank());
        assertDoesNotThrow(() -> OffsetDateTime.parse(reply.getCurrentTime()));
    }
}
