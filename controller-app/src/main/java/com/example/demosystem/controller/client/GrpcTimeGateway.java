package com.example.demosystem.controller.client;

import com.example.demosystem.controller.api.TimeGateway;
import com.example.demosystem.controller.api.TimeResponse;
import com.example.demosystem.controller.error.ServiceUnavailableException;
import com.example.demosystem.grpc.time.TimeReply;
import com.example.demosystem.grpc.time.TimeRequest;
import com.example.demosystem.grpc.time.TimeServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class GrpcTimeGateway implements TimeGateway {

    private final ManagedChannel channel;
    private final TimeServiceGrpc.TimeServiceBlockingStub blockingStub;

    public GrpcTimeGateway(
            @ConfigProperty(name = "clients.service-a.host") String host,
            @ConfigProperty(name = "clients.service-a.grpc-port") int port
    ) {
        this.channel = ManagedChannelBuilder.forAddress(host, port).usePlaintext().build();
        this.blockingStub = TimeServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public TimeResponse currentTime() {
        try {
            TimeReply reply = blockingStub.getCurrentTime(TimeRequest.newBuilder().build());
            return new TimeResponse(reply.getCurrentTime(), reply.getZoneId());
        } catch (StatusRuntimeException exception) {
            throw new ServiceUnavailableException("Time service is temporarily unavailable");
        }
    }

    @PreDestroy
    void shutdown() throws InterruptedException {
        channel.shutdown();
        channel.awaitTermination(5, TimeUnit.SECONDS);
    }
}
