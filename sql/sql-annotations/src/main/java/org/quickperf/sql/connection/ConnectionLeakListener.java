/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.measure.BooleanMeasure;
import org.quickperf.perfrecording.RecordablePerformance;
import org.quickperf.repository.BooleanMeasureRepository;

import java.sql.Connection;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionLeakListener extends ConnectionListener
        implements RecordablePerformance<BooleanMeasure> {

    private final Set<Connection> connections =
            Collections.newSetFromMap(new ConcurrentHashMap<Connection, Boolean>());

    private BooleanMeasure connectionLeak;

    private static final String CONNECTION_LEAK_FILE_NAME = "connection-leak.ser";

    @Override
    public void theDatasourceGetsTheConnection(Connection connection) {
        connections.add(connection);
    }

    @Override
    public void theDatasourceGetsTheConnectionWithUserNameAndPassword(Connection connection) {
        connections.add(connection);
    }

    @Override
    public void close(Connection connection) {
        connections.remove(connection);
    }

    @Override
    public void startRecording(TestExecutionContext testExecutionContext) {
        connections.clear();
        ConnectionListenerRegistry.INSTANCE.register(this);
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        ConnectionListenerRegistry.unregister(this);
        connectionLeak = BooleanMeasure.of(!connections.isEmpty());
        connections.clear();
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            BooleanMeasureRepository.INSTANCE.save(connectionLeak, workingFolder, CONNECTION_LEAK_FILE_NAME);
        }
    }

    @Override
    public BooleanMeasure findRecord(TestExecutionContext testExecutionContext) {
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            return BooleanMeasureRepository.INSTANCE.find(workingFolder, CONNECTION_LEAK_FILE_NAME);
        }
        return connectionLeak;
    }

    @Override
    public void cleanResources() { }

}
