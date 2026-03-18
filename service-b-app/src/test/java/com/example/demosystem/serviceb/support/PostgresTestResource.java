package com.example.demosystem.serviceb.support;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.Map;

public class PostgresTestResource implements QuarkusTestResourceLifecycleManager {

    private static volatile boolean dockerAvailable = true;
    private static volatile String skipReason = "";

    private PostgreSQLContainer<?> postgres;

    @Override
    public Map<String, String> start() {
        try {
            postgres = new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("ordersdb")
                    .withUsername("demo")
                    .withPassword("demo");
            postgres.start();
            dockerAvailable = true;
            skipReason = "";

            return Map.of(
                    "quarkus.datasource.jdbc.url", postgres.getJdbcUrl(),
                    "quarkus.datasource.username", postgres.getUsername(),
                    "quarkus.datasource.password", postgres.getPassword()
            );
        } catch (Exception exception) {
            dockerAvailable = false;
            skipReason = "Docker is unavailable: " + exception.getMessage();
            return fallbackConfig();
        }
    }

    @Override
    public void stop() {
        if (postgres != null) {
            postgres.stop();
        }
    }

    public static boolean isDockerAvailable() {
        return dockerAvailable;
    }

    public static String skipReason() {
        return skipReason;
    }

    private Map<String, String> fallbackConfig() {
        return Map.of(
                "quarkus.datasource.jdbc.url", "jdbc:postgresql://localhost:1/ordersdb",
                "quarkus.datasource.username", "demo",
                "quarkus.datasource.password", "demo"
        );
    }
}
