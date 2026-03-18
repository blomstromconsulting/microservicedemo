package com.example.demosystem.servicea.grpc;

import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;

@ApplicationScoped
public class GrpcServerLifecycle {

    private final TimeGrpcService timeGrpcService;
    private final int configuredPort;
    private volatile Server server;

    public GrpcServerLifecycle(TimeGrpcService timeGrpcService,
                               @ConfigProperty(name = "demo.grpc.port") int configuredPort) {
        this.timeGrpcService = timeGrpcService;
        this.configuredPort = configuredPort;
    }

    void onStart(@jakarta.enterprise.event.Observes StartupEvent ignored) throws IOException {
        server = NettyServerBuilder.forPort(configuredPort)
                .addService(timeGrpcService)
                .build()
                .start();
    }

    void onStop(@jakarta.enterprise.event.Observes ShutdownEvent ignored) {
        if (server != null) {
            server.shutdownNow();
        }
    }

    public int port() {
        return server == null ? configuredPort : server.getPort();
    }
}
