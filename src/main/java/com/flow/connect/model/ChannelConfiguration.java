package com.flow.connect.model;

import java.time.Duration;
import java.util.Map;

public record ChannelConfiguration(
    String endpoint,
    String callbackUrl,
    ChannelCredentials credentials,
    Duration timeout,
    Map<String, String> properties,
    String activeEnvironment,
    Map<String, ChannelEnvironment> environments
) {

    public ChannelConfiguration {
        endpoint = normalize(endpoint);
        callbackUrl = normalize(callbackUrl);
        timeout = timeout == null ? Duration.ofSeconds(30) : timeout;
        properties = properties == null ? Map.of() : Map.copyOf(properties);
        activeEnvironment = normalize(activeEnvironment);
        environments = environments == null ? Map.of() : Map.copyOf(environments);

        if (endpoint == null && environments.isEmpty()) {
            throw new IllegalArgumentException("Either endpoint or environments must be provided");
        }

        if (!environments.isEmpty() && activeEnvironment == null) {
            throw new IllegalArgumentException("activeEnvironment must be provided when environments are configured");
        }

        if (activeEnvironment != null && !environments.containsKey(activeEnvironment)) {
            throw new IllegalArgumentException("Unknown environment: " + activeEnvironment);
        }
    }

    public ChannelConfiguration(String endpoint, ChannelCredentials credentials, Duration timeout, Map<String, String> properties) {
        this(endpoint, null, credentials, timeout, properties, null, Map.of());
    }

    public ChannelConfiguration(String endpoint, String callbackUrl, ChannelCredentials credentials, Duration timeout, Map<String, String> properties) {
        this(endpoint, callbackUrl, credentials, timeout, properties, null, Map.of());
    }

    public ChannelConfiguration(String activeEnvironment, Map<String, ChannelEnvironment> environments) {
        this(null, null, null, null, Map.of(), activeEnvironment, environments);
    }

    public ChannelConfiguration(String callbackUrl, String activeEnvironment, Map<String, ChannelEnvironment> environments) {
        this(null, callbackUrl, null, null, Map.of(), activeEnvironment, environments);
    }

    public ChannelEnvironment currentEnvironment() {
        return activeEnvironment == null ? null : environments.get(activeEnvironment);
    }

    public String resolvedEndpoint() {
        ChannelEnvironment environment = currentEnvironment();
        return environment == null ? endpoint : environment.endpoint();
    }

    public ChannelCredentials resolvedCredentials() {
        ChannelEnvironment environment = currentEnvironment();
        return environment == null ? credentials : environment.credentials();
    }

    public Duration resolvedTimeout() {
        ChannelEnvironment environment = currentEnvironment();
        return environment == null ? timeout : environment.timeout();
    }

    public Map<String, String> resolvedProperties() {
        ChannelEnvironment environment = currentEnvironment();
        if (environment == null) {
            return properties;
        }

        if (properties.isEmpty()) {
            return environment.properties();
        }

        if (environment.properties().isEmpty()) {
            return properties;
        }

        Map<String, String> mergedProperties = new java.util.LinkedHashMap<>(properties);
        mergedProperties.putAll(environment.properties());
        return Map.copyOf(mergedProperties);
    }

    public ChannelConfiguration withActiveEnvironment(String environmentName) {
        return new ChannelConfiguration(endpoint, callbackUrl, credentials, timeout, properties, environmentName, environments);
    }

    public ChannelConfiguration withCallbackUrl(String value) {
        return new ChannelConfiguration(endpoint, value, credentials, timeout, properties, activeEnvironment, environments);
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}