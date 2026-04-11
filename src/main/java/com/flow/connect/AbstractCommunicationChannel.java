package com.flow.connect;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import com.flow.connect.exception.ChannelException;
import com.flow.connect.model.ChannelConfiguration;
import com.flow.connect.model.ChannelMessage;
import com.flow.connect.model.ChannelOperation;
import com.flow.connect.model.OperationResult;
import com.flow.connect.model.PullRequest;
import com.flow.connect.model.PullResult;
import com.flow.connect.model.QueryRequest;
import com.flow.connect.model.QueryResult;

public abstract class AbstractCommunicationChannel implements CommunicationChannel, AutoCloseable {

    private final String channelId;
    private final Set<ChannelOperation> supportedOperations;
    private volatile boolean connected;

    protected AbstractCommunicationChannel(String channelId, ChannelOperation... supportedOperations) {
        this.channelId = Objects.requireNonNull(channelId, "channelId must not be null");
        this.supportedOperations = supportedOperations == null || supportedOperations.length == 0
            ? EnumSet.allOf(ChannelOperation.class)
            : EnumSet.of(supportedOperations[0], supportedOperations);
    }

    @Override
    public final String getChannelId() {
        return channelId;
    }

    @Override
    public final boolean isConnected() {
        return connected;
    }

    @Override
    public final boolean supports(ChannelOperation operation) {
        return supportedOperations.contains(operation);
    }

    @Override
    public final void connect(ChannelConfiguration configuration) throws ChannelException {
        Objects.requireNonNull(configuration, "configuration must not be null");
        doConnect(configuration);
        connected = true;
    }

    @Override
    public final OperationResult push(ChannelMessage message) throws ChannelException {
        ensureSupported(ChannelOperation.PUSH);
        requireConnected();
        Objects.requireNonNull(message, "message must not be null");
        return doPush(message);
    }

    @Override
    public final PullResult pull(PullRequest request) throws ChannelException {
        ensureSupported(ChannelOperation.PULL);
        requireConnected();
        Objects.requireNonNull(request, "request must not be null");
        return doPull(request);
    }

    @Override
    public final QueryResult query(QueryRequest request) throws ChannelException {
        ensureSupported(ChannelOperation.QUERY);
        requireConnected();
        Objects.requireNonNull(request, "request must not be null");
        return doQuery(request);
    }

    protected final void requireConnected() throws ChannelException {
        if (!connected) {
            throw new ChannelException("Channel '" + channelId + "' is not connected.");
        }
    }

    protected final void markConnected() {
        connected = true;
    }

    protected final void markDisconnected() {
        connected = false;
    }

    private void ensureSupported(ChannelOperation operation) throws ChannelException {
        if (!supports(operation)) {
            throw new ChannelException("Channel '" + channelId + "' does not support operation " + operation + ".");
        }
    }

    /**
     * Close the channel and release resources. Implementations should override
     * doClose() to perform resource-specific cleanup (e.g., closing HTTP connections,
     * clearing tokens, etc.). The base class will handle markDisconnected() after this
     * method completes.
     *
     * @throws ChannelException if an error occurs during cleanup
     */
    @Override
    public final void close() throws ChannelException {
        try {
            doClose();
        } finally {
            markDisconnected();
        }
    }

    /**
     * Template method for subclasses to implement resource cleanup.
     * Called by the final close() method before marking channel as disconnected.
     *
     * @throws ChannelException if an error occurs during cleanup
     */
    protected abstract void doClose() throws ChannelException;

    protected abstract void doConnect(ChannelConfiguration configuration) throws ChannelException;

    protected abstract OperationResult doPush(ChannelMessage message) throws ChannelException;

    protected abstract PullResult doPull(PullRequest request) throws ChannelException;

    protected abstract QueryResult doQuery(QueryRequest request) throws ChannelException;
}