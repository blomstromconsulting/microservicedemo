package com.example.demosystem.servicea.grpc;

import com.example.demosystem.grpc.time.TimeReply;
import com.example.demosystem.grpc.time.TimeRequest;
import com.example.demosystem.grpc.time.TimeServiceGrpc;
import io.grpc.stub.StreamObserver;
import jakarta.inject.Singleton;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Singleton
public class TimeGrpcService extends TimeServiceGrpc.TimeServiceImplBase {

    private final TimeProvider timeProvider;

    public TimeGrpcService(TimeProvider timeProvider) {
        this.timeProvider = timeProvider;
    }

    @Override
    public void getCurrentTime(TimeRequest request, StreamObserver<TimeReply> responseObserver) {
        ZoneId zoneId = timeProvider.clock().getZone();
        OffsetDateTime currentTime = OffsetDateTime.now(timeProvider.clock());

        TimeReply reply = TimeReply.newBuilder()
                .setCurrentTime(currentTime.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME))
                .setZoneId(zoneId.getId())
                .build();

        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }
}
