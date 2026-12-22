/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql;

import io.quarkus.arc.Arc;
import io.quarkus.arc.ArcContainer;
import io.quarkus.runtime.test.TestScopeSetup;
import org.quickperf.sql.connection.PendingConnectionLeakChecks;
import org.quickperf.sql.connection.TestManagedTransaction;

/**
 * When a transaction is still active at the end of the test method, makes {@code @ExpectNoConnectionLeak} wait for the
 * end of the test before looking for a leak: Hibernate ORM keeps the connection of a transaction open until then.
 * <p>
 * Quarkus calls {@link #setup(boolean)} before the {@code @BeforeEach} methods of each test, and
 * {@link #tearDown(boolean)} after its {@code @AfterEach} methods. It finds this class with
 * {@code META-INF/services/io.quarkus.runtime.test.TestScopeSetup}.
 */
public class QuickPerfConnectionLeakTestScopeSetup implements TestScopeSetup {

    private static final TestManagedTransaction JTA_TRANSACTION = new JtaTransactionOfCurrentThread();

    @Override
    public void setup(boolean isQuarkusIntegrationTest) {
        PendingConnectionLeakChecks.allowDuring(JTA_TRANSACTION);
    }

    @Override
    public void tearDown(boolean isQuarkusIntegrationTest) {
        endTheRequestScope();
        PendingConnectionLeakChecks.verifyAndClear();
    }

    // Rolls back a transaction begun with QuarkusTransaction.begin() and not ended by the test. ArC, the CDI container of
    // Quarkus, does it in its own TestScopeSetup, called before or after this one depending on the class path. Ending the
    // request scope twice has no effect.
    private void endTheRequestScope() {
        ArcContainer container = Arc.container();
        // Null in the JVM of a @QuarkusIntegrationTest test: the application runs in another process
        if (container != null) {
            container.requestContext().terminate();
        }
    }

}
