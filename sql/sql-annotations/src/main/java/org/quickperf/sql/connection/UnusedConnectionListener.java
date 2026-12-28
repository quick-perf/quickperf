/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.perfrecording.RecordablePerformance;
import org.quickperf.repository.ObjectFileRepository;

import java.sql.Connection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;

public class UnusedConnectionListener extends ConnectionListener
        implements RecordablePerformance<UnusedConnection> {

    // The connections obtained during the recording, with what to report if they are not used. A connection obtained
    // before the recording also notifies this listener.
    private final ConcurrentMap<Connection, UnusedConnection> openConnections = new ConcurrentHashMap<>();

    // Written by the threads closing the connections, which can be other ones than the thread of the test
    private final AtomicReference<UnusedConnection> unusedConnection = new AtomicReference<>(UnusedConnection.NONE);

    private static final String UNUSED_CONNECTION_FILE_NAME = "unused-connection.ser";

    @Override
    public void theDatasourceGetsTheConnection(Connection connection) {
        openConnections.put(connection, UnusedConnection.OTHER);
    }

    @Override
    public void theDatasourceGetsTheConnectionWithUserNameAndPassword(Connection connection) {
        openConnections.put(connection, UnusedConnection.OTHER);
    }

    @Override
    public void commit(Connection connection) {
        openConnections.replace(connection, UnusedConnection.OF_A_TRANSACTION);
    }

    @Override
    public void rollback(Connection connection) {
        openConnections.replace(connection, UnusedConnection.OF_A_TRANSACTION);
    }

    @Override
    public void close(Connection connection) {
        UnusedConnection toReport = openConnections.remove(connection);
        if (toReport == null || !((QuickPerfDatabaseConnection) connection).isUnused()) {
            return;
        }
        if (toReport == UnusedConnection.OF_A_TRANSACTION) {
            // One unused connection of a transaction is enough to display the hint
            unusedConnection.set(toReport);
        } else {
            unusedConnection.compareAndSet(UnusedConnection.NONE, toReport);
        }
    }

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        openConnections.clear();
        unusedConnection.set(UnusedConnection.NONE);
        ConnectionListenerRegistry.INSTANCE.register(this);
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        ConnectionListenerRegistry.unregister(this);
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            ObjectFileRepository.INSTANCE.save(workingFolder, UNUSED_CONNECTION_FILE_NAME, unusedConnection.get());
        }
    }

    @Override
    public UnusedConnection findRecord(TestExecutionContext testExecutionContext) {
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            String workingFolderPath = testExecutionContext.getWorkingFolder().getPath();
            return (UnusedConnection) ObjectFileRepository.INSTANCE.find(workingFolderPath, UNUSED_CONNECTION_FILE_NAME);
        }
        return unusedConnection.get();
    }

    @Override
    public void cleanResources() { }

}
