/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql;

import io.quarkus.arc.Arc;
import io.quarkus.arc.ArcContainer;
import jakarta.transaction.Status;
import jakarta.transaction.SystemException;
import jakarta.transaction.UserTransaction;
import org.quickperf.sql.connection.TestManagedTransaction;

/**
 * The JTA transaction of the test. It is still active at the end of the test method if, for example, a
 * {@code @BeforeEach} method calls {@code QuarkusTransaction.begin()}, and an {@code @AfterEach} method
 * {@code QuarkusTransaction.rollback()}, or Quarkus rolls the transaction back when it ends the request scope of the
 * test. The transaction of {@code @TestTransaction} ends before QuickPerf stops recording.
 * <p>
 * Known limit: outside a transaction, Hibernate ORM can keep a connection open until the end of the request scope, after
 * {@code Session.doWork} or the loading of a lazy association for example. {@code @ExpectNoConnectionLeak} reports it.
 */
final class JtaTransactionOfCurrentThread implements TestManagedTransaction {

    // Not QuarkusTransaction.isActive(), deprecated for removal since Quarkus 3.22: its replacement does not exist in
    // the first supported versions
    @Override
    public boolean isActive() {
        ArcContainer container = Arc.container();
        if (container == null) {
            // In the JVM of a @QuarkusIntegrationTest test: the application runs in another process
            return false;
        }
        UserTransaction userTransaction = container.instance(UserTransaction.class).get();
        try {
            return userTransaction != null && userTransaction.getStatus() != Status.STATUS_NO_TRANSACTION;
        } catch (SystemException e) {
            throw new IllegalStateException("[QUICK PERF] Unable to get the status of the JTA transaction", e);
        }
    }

}
