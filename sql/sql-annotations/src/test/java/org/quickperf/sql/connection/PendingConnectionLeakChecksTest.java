/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.quickperf.TestExecutionContext;
import org.quickperf.WorkingFolder;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class PendingConnectionLeakChecksTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private final TestManagedTransaction transaction = mock(TestManagedTransaction.class);

    private final TestExecutionContext context = mock(TestExecutionContext.class);

    private final ConnectionLeakListener listener = new ConnectionLeakListener();

    @After
    public void clear_the_pending_checks() {
        // Replaces the checks left by a failed test: executing them could throw an error
        PendingConnectionLeakChecks.allowDuring(transaction);
        PendingConnectionLeakChecks.verifyAndClear();
    }

    @Test public void
    should_report_the_leak_at_the_end_of_the_test_method_if_nothing_executes_the_check_later() {

        // WHEN
        executeTestMethodObtainingAConnection(listener);

        // THEN
        assertThat(evaluationFindsALeak(listener)).isTrue();

    }

    @Test public void
    should_report_the_leak_at_the_end_of_the_test_method_if_the_transaction_has_already_ended() {

        // GIVEN
        when(transaction.isActive()).thenReturn(false);
        PendingConnectionLeakChecks.allowDuring(transaction);

        // WHEN
        executeTestMethodObtainingAConnection(listener);

        // THEN
        assertThat(evaluationFindsALeak(listener)).isTrue();

    }

    @Test public void
    should_not_report_a_connection_closed_at_the_end_of_the_transaction() throws SQLException {

        // GIVEN
        beginTransaction();

        // WHEN
        Connection connection = executeTestMethodObtainingAConnection(listener);
        boolean leakAtTheEndOfTheTestMethod = evaluationFindsALeak(listener);
        connection.close();
        PendingConnectionLeakChecks.verifyAndClear();

        // THEN
        assertThat(leakAtTheEndOfTheTestMethod).isFalse();

    }

    @Test public void
    should_report_a_connection_still_open_after_the_transaction() {

        // GIVEN
        beginTransaction();

        // WHEN
        executeTestMethodObtainingAConnection(listener);
        boolean leakAtTheEndOfTheTestMethod = evaluationFindsALeak(listener);

        // THEN
        assertThat(leakAtTheEndOfTheTestMethod).isFalse();
        assertThatTheLeakIsReportedAfterTheTransaction();

    }

    @Test public void
    should_report_a_connection_still_open_after_the_transaction_if_another_test_of_the_transaction_has_no_leak()
            throws SQLException {

        // GIVEN
        beginTransaction();
        ConnectionLeakListener otherListener = new ConnectionLeakListener();

        // WHEN
        executeTestMethodObtainingAConnection(listener);
        evaluationFindsALeak(listener);
        Connection connectionOfTheOtherTest = executeTestMethodObtainingAConnection(otherListener);
        evaluationFindsALeak(otherListener);
        connectionOfTheOtherTest.close();

        // THEN
        assertThatTheLeakIsReportedAfterTheTransaction();

    }

    // QuickPerf does not evaluate a test aborted before the end of its test method
    @Test public void
    should_not_report_the_leak_of_a_test_that_quick_perf_does_not_evaluate() {

        // GIVEN
        beginTransaction();

        // WHEN
        executeTestMethodObtainingAConnection(listener);

        // THEN
        PendingConnectionLeakChecks.verifyAndClear();

    }

    // For example with JUnit 4, if an @After method ends the transaction
    @Test public void
    should_let_the_evaluation_of_the_test_report_the_leak_if_it_follows_the_end_of_the_transaction() {

        // GIVEN
        beginTransaction();

        // WHEN
        executeTestMethodObtainingAConnection(listener);
        PendingConnectionLeakChecks.verifyAndClear();

        // THEN
        assertThat(evaluationFindsALeak(listener)).isTrue();

    }

    @Test public void
    should_correct_the_record_of_a_dedicated_jvm_if_the_connection_is_closed_at_the_end_of_the_transaction() throws SQLException {

        // GIVEN
        executeTheTestInADedicatedJvm();
        beginTransaction();

        // WHEN
        Connection connection = executeTestMethodObtainingAConnection(listener);
        boolean leakIfTheCheckWereNeverExecuted = evaluationFindsALeak(listener);
        connection.close();
        PendingConnectionLeakChecks.verifyAndClear();

        // THEN
        assertThat(leakIfTheCheckWereNeverExecuted).isTrue();
        assertThat(evaluationFindsALeak(listener)).isFalse();

    }

    @Test public void
    should_let_the_jvm_that_started_a_dedicated_jvm_report_the_leak() {

        // GIVEN
        executeTheTestInADedicatedJvm();
        beginTransaction();

        // WHEN
        executeTestMethodObtainingAConnection(listener);
        PendingConnectionLeakChecks.verifyAndClear();

        // THEN
        assertThat(evaluationFindsALeak(listener)).isTrue();

    }

    private void beginTransaction() {
        when(transaction.isActive()).thenReturn(true);
        PendingConnectionLeakChecks.allowDuring(transaction);
    }

    private void executeTheTestInADedicatedJvm() {
        WorkingFolder workingFolder = mock(WorkingFolder.class);
        when(workingFolder.getPath()).thenReturn(temporaryFolder.getRoot().getPath());
        when(context.testExecutionUsesTwoJVMs()).thenReturn(true);
        when(context.getWorkingFolder()).thenReturn(workingFolder);
    }

    private Connection executeTestMethodObtainingAConnection(ConnectionLeakListener listener) {
        listener.startRecording(context);
        QuickPerfDatabaseConnection connection = QuickPerfDatabaseConnection.buildFrom(mock(Connection.class));
        connection.theDatasourceGetsTheConnection();
        listener.stopRecording(context);
        return connection;
    }

    // QuickPerf reads the record when it evaluates the test
    private boolean evaluationFindsALeak(ConnectionLeakListener listener) {
        return listener.findRecord(context).isTrue();
    }

    private static void assertThatTheLeakIsReportedAfterTheTransaction() {
        assertThatThrownBy(new ThrowingCallable() {
            @Override
            public void call() {
                PendingConnectionLeakChecks.verifyAndClear();
            }
        })
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("[PERF] Database connection leak");
    }

}
