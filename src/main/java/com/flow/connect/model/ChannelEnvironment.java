package com.flow.connect.model;

import java.time.Duration;
import java.util.Map;

public record ChannelEnvironment(
    String endpoint,
    ChannelCredentials credentials,
    Duration timeout,
    Map<String, String> properties
) {

    public ChannelEnvironment {
        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException("endpoint must not be blank");
        }
        timeout = timeout == null ? Duration.ofSeconds(30) : timeout;
        properties = properties == null ? Map.of() : Map.copyOf(properties);
    }
}