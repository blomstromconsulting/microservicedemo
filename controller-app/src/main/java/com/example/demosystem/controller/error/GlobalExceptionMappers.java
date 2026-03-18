package com.example.demosystem.controller.error;

import com.example.demosystem.controller.api.ErrorResponse;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

public final class GlobalExceptionMappers {

    private GlobalExceptionMappers() {
    }

    @Provider
    public static class ServiceUnavailableMapper implements ExceptionMapper<ServiceUnavailableException> {

        @Override
        public Response toResponse(ServiceUnavailableException exception) {
            return Response.status(Response.Status.SERVICE_UNAVAILABLE)
                    .entity(new ErrorResponse("SERVICE_UNAVAILABLE", exception.getMessage()))
                    .build();
        }
    }

    @Provider
    public static class ResourceNotFoundMapper implements ExceptionMapper<ResourceNotFoundException> {

        @Override
        public Response toResponse(ResourceNotFoundException exception) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(new ErrorResponse("NOT_FOUND", exception.getMessage()))
                    .build();
        }
    }

    @Provider
    public static class BadRequestMapper implements ExceptionMapper<BadRequestException> {

        @Override
        public Response toResponse(BadRequestException exception) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("BAD_REQUEST", exception.getMessage()))
                    .build();
        }
    }
}
