# Project Guidelines

## Architecture

This project is a small Maven-based Java API for defining protocol-neutral communication channels under the `com.flow.connect` namespace.

Treat `CommunicationChannel` as the public contract and `AbstractCommunicationChannel` as the preferred extension point for concrete adapters such as mail, AS2, or web service integrations.

Keep the core module implementation-agnostic. Add protocol-specific behavior in new classes and packages without coupling the base API to a specific transport or vendor.

## Build And Test

Use Java 25 features and preserve the Maven compiler release configured in [pom.xml](../pom.xml).

Use `mvn clean package` from the workspace root to validate changes. There is currently no test suite, so do not claim test coverage unless tests are added and run.

## Conventions

Preserve the `com.flow.connect` package structure for the shared API surface.

Prefer immutable records for request and response models. Keep the existing validation approach in compact constructors, including defensive copies for arrays and collections.

When extending `AbstractCommunicationChannel`, keep connection-state checks and supported-operation validation in the base class. Put protocol-specific behavior in the protected `doConnect`, `doPush`, `doPull`, and `doQuery` methods.

Use `ChannelException` for channel operation failures instead of introducing unchecked exceptions for normal error handling paths.

Keep public APIs small and transport-neutral. Avoid adding protocol-specific fields or assumptions to the shared models unless they are broadly applicable across channel types.

## Documentation

See [README.md](../README.md) for the current build command and the example channel implementation pattern. Link to it instead of duplicating the example in new documentation.