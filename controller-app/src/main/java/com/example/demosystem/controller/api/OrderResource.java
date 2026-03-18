package com.example.demosystem.controller.api;

import jakarta.validation.Valid;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    private final OrderGateway orderGateway;

    public OrderResource(OrderGateway orderGateway) {
        this.orderGateway = orderGateway;
    }

    @GET
    public List<OrderResponse> listOrders() {
        return orderGateway.listOrders();
    }

    @POST
    public Response createOrder(@Valid CreateOrderRequest request) {
        OrderResponse response = orderGateway.createOrder(request);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteOrder(@PathParam("id") long id) {
        orderGateway.deleteOrder(id);
        return Response.noContent().build();
    }
}
