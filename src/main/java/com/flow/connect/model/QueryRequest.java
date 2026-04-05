package com.flow.connect.model;

import java.util.Map;

public record QueryRequest(String expression, Map<String, String> parameters) {

    public QueryRequest {
        if (expression == null || expression.isBlank()) {
            throw new IllegalArgumentException("expression must not be blank");
        }
        parameters = parameters == null ? Map.of() : Map.copyOf(parameters);
    }
}