/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The <code>ExpectAllConnectionsUsed</code> annotation verifies that all the database connections obtained from
 * {@link javax.sql.DataSource} are used. The test will fail if the tested code gets a connection and closes it without
 * using it. A test that gets no connection passes. {@link ExpectNoConnectionLeak} detects the connections that are not
 * closed.
 *
 * <br><br>
 * An unused connection is not available for the other threads until it is closed. A common cause is a transaction that
 * executes no SQL statement, because the connection is often taken when the transaction begins.
 *
 * <br><br>
 * <h3>Example:</h3>
 * A test using this annotation and executing the code below will fail if there is no book to save.
 * <pre>
 *      try (Connection connection = dataSource.getConnection()) {
 *          for (Book book : books) {
 *              save(book, connection);
 *          }
 *      }
 * </pre>
 *
 * <br><br>
 * <h3>Notes:</h3>
 * Creating a statement, reading the metadata of the connection, checking its validity or unwrapping it is a use, for
 * example. Configuring the connection, committing or rolling back is not.
 *
 * <br><br>
 * In a Spring transaction, several connections obtained from a <code>TransactionAwareDataSourceProxy</code> can share
 * one connection of the pool. If QuickPerf proxies this data source and not the pool, the test will fail if one of
 * these connections is closed without being used, even if another one executes SQL. To avoid it, declare the pool as a
 * bean (Spring 4 or later), or build the QuickPerf proxy around the pool. Create the
 * <code>TransactionAwareDataSourceProxy</code> and the transaction manager with this bean or this proxy.
 *
 * @see AllowUnusedConnections
 */
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface ExpectAllConnectionsUsed {

}
