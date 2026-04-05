package com.flow.connect.model;

import java.util.Map;

public record PullRequest(int maxMessages, Map<String, String> filters) {

    public PullRequest {
        if (maxMessages <= 0) {
            throw new IllegalArgumentException("maxMessages must be greater than zero");
        }
        filters = filters == null ? Map.of() : Map.copyOf(filters);
    }
}