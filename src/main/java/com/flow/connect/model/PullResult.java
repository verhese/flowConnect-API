package com.flow.connect.model;

import java.time.Instant;
import java.util.List;

public record PullResult(List<ChannelMessage> messages, Instant completedAt) {

    public PullResult {
        messages = messages == null ? List.of() : List.copyOf(messages);
        completedAt = completedAt == null ? Instant.now() : completedAt;
    }

    public static PullResult empty() {
        return new PullResult(List.of(), Instant.now());
    }
}