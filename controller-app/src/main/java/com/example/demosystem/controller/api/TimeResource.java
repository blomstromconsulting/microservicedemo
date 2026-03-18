package com.example.demosystem.controller.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/api/time")
@Produces(MediaType.APPLICATION_JSON)
public class TimeResource {

    private final TimeGateway timeGateway;

    public TimeResource(TimeGateway timeGateway) {
        this.timeGateway = timeGateway;
    }

    @GET
    public TimeResponse getCurrentTime() {
        return timeGateway.currentTime();
    }
}
