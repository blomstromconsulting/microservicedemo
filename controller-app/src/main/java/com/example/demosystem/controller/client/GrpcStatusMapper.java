package com.example.demosystem.controller.client;

import com.example.demosystem.controller.error.ResourceNotFoundException;
import com.example.demosystem.controller.error.ServiceUnavailableException;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import jakarta.ws.rs.BadRequestException;

final class GrpcStatusMapper {

    private GrpcStatusMapper() {
    }

    static RuntimeException map(StatusRuntimeException exception, String unavailableMessage) {
        Status status = exception.getStatus();
        return switch (status.getCode()) {
            case UNAVAILABLE -> new ServiceUnavailableException(unavailableMessage);
            case NOT_FOUND -> new ResourceNotFoundException(status.getDescription() == null ? "Resource not found" : status.getDescription());
            case INVALID_ARGUMENT -> new BadRequestException(status.getDescription() == null ? "Invalid request" : status.getDescription());
            default -> exception;
        };
    }
}
