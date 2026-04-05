package com.flow.connect.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record QueryResult(List<Map<String, Object>> records, Instant completedAt) {

    public QueryResult {
        records = records == null ? List.of() : List.copyOf(records);
        completedAt = completedAt == null ? Instant.now() : completedAt;
    }

    public static QueryResult empty() {
        return new QueryResult(List.of(), Instant.now());
    }
}