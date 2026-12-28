/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.junit.After;
import org.junit.Test;
import org.quickperf.TestExecutionContext;

import java.sql.Connection;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

public class UnusedConnectionListenerConcurrencyTest {

    private static final int ITERATIONS = 20_000;
    private static final int AWAIT_SECONDS = 30;

    private final ExecutorService otherThread = Executors.newSingleThreadExecutor();

    @After
    public void tearDown() {
        otherThread.shutdownNow();
    }

    // The hint on the transactions of Spring is only displayed for OF_A_TRANSACTION
    @Test public void
    should_keep_the_unused_connection_of_a_transaction_if_another_unused_connection_is_closed_at_the_same_time() throws Exception {

        TestExecutionContext context = mock(TestExecutionContext.class);
        Connection connectionOfATransaction = QuickPerfDatabaseConnection.buildFrom(mock(Connection.class));
        Connection otherConnection = QuickPerfDatabaseConnection.buildFrom(mock(Connection.class));
        CyclicBarrier bothThreadsReady = new CyclicBarrier(2);

        for (int i = 0; i < ITERATIONS; i++) {

            // GIVEN
            UnusedConnectionListener listener = new UnusedConnectionListener();
            listener.theDatasourceGetsTheConnection(connectionOfATransaction);
            listener.commit(connectionOfATransaction);
            listener.theDatasourceGetsTheConnection(otherConnection);

            // WHEN
            Future<?> otherClose = otherThread.submit(closeWhenReady(listener, otherConnection, bothThreadsReady));
            closeWhenReady(listener, connectionOfATransaction, bothThreadsReady).call();
            otherClose.get(AWAIT_SECONDS, TimeUnit.SECONDS);

            // THEN
            assertThat(listener.findRecord(context)).as("iteration " + i).isEqualTo(UnusedConnection.OF_A_TRANSACTION);

        }

    }

    private static Callable<Void> closeWhenReady(final UnusedConnectionListener listener, final Connection connection
                                               , final CyclicBarrier bothThreadsReady) {
        return new Callable<Void>() {
            @Override
            public Void call() throws Exception {
                bothThreadsReady.await(AWAIT_SECONDS, TimeUnit.SECONDS);
                listener.close(connection);
                return null;
            }
        };
    }

}
