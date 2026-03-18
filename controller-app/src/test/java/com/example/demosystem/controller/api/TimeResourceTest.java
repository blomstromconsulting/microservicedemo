package com.example.demosystem.controller.api;

import com.example.demosystem.controller.client.GrpcTimeGateway;
import io.quarkus.test.junit.QuarkusMock;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.when;

@QuarkusTest
class TimeResourceTest {

    private GrpcTimeGateway timeGateway;

    @BeforeEach
    void setUp() {
        timeGateway = Mockito.mock(GrpcTimeGateway.class);
        QuarkusMock.installMockForType(timeGateway, GrpcTimeGateway.class);
    }

    @Test
    void shouldReturnCurrentTime() {
        when(timeGateway.currentTime()).thenReturn(new TimeResponse("2026-03-16T10:15:30Z", "UTC"));

        given()
                .when().get("/api/time")
                .then()
                .statusCode(200)
                .body("currentTime", equalTo("2026-03-16T10:15:30Z"))
                .body("zoneId", equalTo("UTC"));
    }
}
