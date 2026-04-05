package com.flow.connect.model;

import java.util.Map;
import java.util.Objects;

public record ChannelMessage(String id, byte[] payload, Map<String, String> headers) {

    public ChannelMessage {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(payload, "payload must not be null");
        payload = payload.clone();
        headers = headers == null ? Map.of() : Map.copyOf(headers);
    }

    @Override
    public byte[] payload() {
        return payload.clone();
    }
}