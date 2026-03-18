package com.example.demosystem.serviceb.grpc;

import com.example.demosystem.grpc.order.ListOrdersRequest;
import com.example.demosystem.serviceb.service.BackendUnavailableException;
import com.example.demosystem.serviceb.service.OrderApplicationService;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.output.MigrateResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderGrpcResilienceTest {

    @Mock
    Flyway flyway;

    @Mock
    OrderApplicationService orderApplicationService;

    @Test
    void shouldRecoverWhenDatabaseBecomesAvailableLater() {
        var bootstrapManager = new com.example.demosystem.serviceb.service.DatabaseBootstrapManager(flyway);
        when(flyway.migrate())
                .thenThrow(new RuntimeException("db down"))
                .thenReturn(mock(MigrateResult.class));

        org.junit.jupiter.api.Assertions.assertThrows(BackendUnavailableException.class, bootstrapManager::ensureReady);
        assertDoesNotThrow(bootstrapManager::ensureReady);
        assertTrue(bootstrapManager.isReady());
    }

    @Test
    void shouldMapBackendOutageToGrpcUnavailable() {
        when(orderApplicationService.listOrders())
                .thenThrow(new BackendUnavailableException("Order service database is temporarily unavailable"));

        OrderGrpcService grpcService = new OrderGrpcService(orderApplicationService);
        RecordingObserver observer = new RecordingObserver();

        grpcService.listOrders(ListOrdersRequest.newBuilder().build(), observer);

        StatusRuntimeException exception = assertInstanceOf(StatusRuntimeException.class, observer.error);
        assertEquals(Status.Code.UNAVAILABLE, Status.fromThrowable(exception).getCode());
    }

    private static final class RecordingObserver implements StreamObserver<com.example.demosystem.grpc.order.ListOrdersReply> {
        private Throwable error;

        @Override
        public void onNext(com.example.demosystem.grpc.order.ListOrdersReply value) {
        }

        @Override
        public void onError(Throwable throwable) {
            this.error = throwable;
        }

        @Override
        public void onCompleted() {
        }
    }
}
