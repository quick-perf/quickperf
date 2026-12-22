/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;
import org.quickperf.issue.PerfIssue;
import org.quickperf.measure.BooleanMeasure;
import org.quickperf.perfrecording.RecordablePerformance;
import org.quickperf.repository.BooleanMeasureRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionLeakListener extends ConnectionListener
        implements RecordablePerformance<BooleanMeasure> {

    private final Set<Connection> connections =
            Collections.newSetFromMap(new ConcurrentHashMap<Connection, Boolean>());

    private List<Connection> connectionsOpenAtTheEndOfTheTestMethod;

    private BooleanMeasure connectionLeak;

    // Null when the test is executed in the JVM reporting its issues
    private WorkingFolder workingFolderOfNewJvm;

    // QuickPerf reads the record when it evaluates the test. It never reads it if the test is aborted before the end of
    // its test method, by a failed assumption for example.
    private boolean recordRead;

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
        recordRead = false;
        ConnectionListenerRegistry.INSTANCE.register(this);
    }

    @Override
    public void stopRecording(TestExecutionContext testExecutionContext) {
        ConnectionListenerRegistry.unregister(this);
        connectionsOpenAtTheEndOfTheTestMethod = new ArrayList<Connection>(connections);
        connections.clear();
        connectionLeak = BooleanMeasure.of(!connectionsOpenAtTheEndOfTheTestMethod.isEmpty());
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            // Before postponing the check: if it were never executed, the leak would still be reported
            workingFolderOfNewJvm = testExecutionContext.getWorkingFolder();
            saveConnectionLeakOfNewJvm();
        }
        if (connectionLeak.isTrue() && PendingConnectionLeakChecks.postpone(this)) {
            connectionLeak = BooleanMeasure.FALSE;
        }
    }

    private void saveConnectionLeakOfNewJvm() {
        BooleanMeasureRepository.INSTANCE.save(connectionLeak, workingFolderOfNewJvm, CONNECTION_LEAK_FILE_NAME);
    }

    /**
     * @return the issue to report in this JVM
     */
    PerfIssue verifyPendingCheck() {
        connectionLeak = BooleanMeasure.of(isAConnectionStillOpen());
        if (workingFolderOfNewJvm != null) {
            // The JVM that started this one reads the record, and reports the issue
            saveConnectionLeakOfNewJvm();
            return PerfIssue.NONE;
        }
        if (!recordRead) {
            // Nothing to report for an aborted test. If QuickPerf evaluates the test later, it reads the updated record.
            return PerfIssue.NONE;
        }
        // The verifier does not use the annotation
        return ConnectionLeakVerifier.INSTANCE.verifyPerfIssue(null, connectionLeak);
    }

    // The listener is unregistered at the end of the test method: it no longer receives the calls to close()
    private boolean isAConnectionStillOpen() {
        for (Connection connection : connectionsOpenAtTheEndOfTheTestMethod) {
            if (!((QuickPerfDatabaseConnection) connection).isCloseCalled()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public BooleanMeasure findRecord(TestExecutionContext testExecutionContext) {
        if (testExecutionContext.testExecutionUsesTwoJVMs()) {
            WorkingFolder workingFolder = testExecutionContext.getWorkingFolder();
            return BooleanMeasureRepository.INSTANCE.find(workingFolder, CONNECTION_LEAK_FILE_NAME);
        }
        recordRead = true;
        return connectionLeak;
    }

    @Override
    public void cleanResources() { }

}
