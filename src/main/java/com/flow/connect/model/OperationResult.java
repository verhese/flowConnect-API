package com.flow.connect.model;

import java.time.Instant;

public record OperationResult(
    ChannelOperation operation,
    boolean success,
    String reference,
    String message,
    Instant completedAt
) {

    public static OperationResult success(ChannelOperation operation, String reference, String message) {
        return new OperationResult(operation, true, reference, message, Instant.now());
    }

    public static OperationResult failure(ChannelOperation operation, String reference, String message) {
        return new OperationResult(operation, false, reference, message, Instant.now());
    }
}