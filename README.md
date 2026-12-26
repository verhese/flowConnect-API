# Flow Connect API

This project provides a small Java API for defining communication channels to external systems. The public contract is intentionally protocol-neutral so it can be implemented by projects that integrate with mail servers, AS2 endpoints, web services, file drops, or similar systems.

## Build

```powershell
mvn clean package
```

Use `mvn clean install` to make the JAR available to sibling FlowConnect projects
locally, and push a version tag to publish it to GitHub Packages. See
[BUILD.md](BUILD.md) for local installation, GitHub Packages publishing, and
consumer authentication details.

## Main API

The central interface is `CommunicationChannel` in the `com.flow.connect` namespace. It exposes four core actions:

- `connect`
- `push`
- `pull`
- `query`

`AbstractCommunicationChannel` is included as an optional base class for implementers that want consistent connection-state handling and operation validation.

`ChannelConfiguration` supports both a single endpoint definition and named environments such as `acceptance`, `test`, `live`, or `bto`. Implementations can use `resolvedEndpoint()`, `resolvedCredentials()`, `resolvedTimeout()`, and `resolvedProperties()` to work against the currently selected environment.

## Environment Example

```java
ChannelConfiguration configuration = new ChannelConfiguration(
    null,
    null,
    null,
    Map.of("tenant", "north-europe"),
    "acceptance",
    Map.of(
        "acceptance", new ChannelEnvironment(
            "https://acc.example.com/api",
            new ChannelCredentials("acc-user", "secret"),
            Duration.ofSeconds(20),
            Map.of("region", "eu")
        ),
        "live", new ChannelEnvironment(
            "https://live.example.com/api",
            new ChannelCredentials("live-user", "secret"),
            Duration.ofSeconds(10),
            Map.of("region", "eu")
        )
    )
);

String endpoint = configuration.resolvedEndpoint();
```

## Example

```java
package com.flow.connect.mail;

import com.flow.connect.AbstractCommunicationChannel;
import com.flow.connect.exception.ChannelException;
import com.flow.connect.model.ChannelConfiguration;
import com.flow.connect.model.ChannelMessage;
import com.flow.connect.model.ChannelOperation;
import com.flow.connect.model.OperationResult;
import com.flow.connect.model.PullRequest;
import com.flow.connect.model.PullResult;
import com.flow.connect.model.QueryRequest;
import com.flow.connect.model.QueryResult;

public final class MailChannel extends AbstractCommunicationChannel {

    public MailChannel() {
        super("mail", ChannelOperation.PUSH, ChannelOperation.PULL, ChannelOperation.QUERY);
    }

    @Override
    protected void doConnect(ChannelConfiguration configuration) throws ChannelException {
        // Open the protocol-specific connection here.
    }

    @Override
    protected OperationResult doPush(ChannelMessage message) throws ChannelException {
        return OperationResult.success(ChannelOperation.PUSH, message.id(), "Mail sent");
    }

    @Override
    protected PullResult doPull(PullRequest request) throws ChannelException {
        return PullResult.empty();
    }

    @Override
    protected QueryResult doQuery(QueryRequest request) throws ChannelException {
        return QueryResult.empty();
    }
}
```