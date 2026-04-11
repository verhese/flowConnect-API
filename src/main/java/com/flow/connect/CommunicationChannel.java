package com.flow.connect;

import com.flow.connect.exception.ChannelException;
import com.flow.connect.model.ChannelConfiguration;
import com.flow.connect.model.ChannelMessage;
import com.flow.connect.model.ChannelOperation;
import com.flow.connect.model.OperationResult;
import com.flow.connect.model.PullRequest;
import com.flow.connect.model.PullResult;
import com.flow.connect.model.QueryRequest;
import com.flow.connect.model.QueryResult;

public interface CommunicationChannel {

    String getChannelId();

    boolean isConnected();

    void connect(ChannelConfiguration configuration) throws ChannelException;

    OperationResult push(ChannelMessage message) throws ChannelException;

    PullResult pull(PullRequest request) throws ChannelException;

    QueryResult query(QueryRequest request) throws ChannelException;

    /**
     * Close the communication channel and release all associated resources.
     * This method is idempotent—it can be called multiple times safely.
     *
     * @throws ChannelException if an error occurs during resource cleanup
     */
    void close() throws ChannelException;

    default boolean supports(ChannelOperation operation) {
        return true;
    }
}