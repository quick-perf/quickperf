/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql;

import org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;

import java.sql.Connection;

/**
 * Called by the Agroal pool, io.agroal.pool.DataSource, in test mode: the deployment module of the extension
 * transforms each of its public methods returning a connection so that they return the QuickPerf proxy of the
 * connection.
 * <p>
 * The bytecode transformation calls this class, and not quick-perf-sql-annotations, so that a change of
 * quick-perf-sql-annotations does not change the transformation.
 * <p>
 * Other code names this class by its name. On a rename or a move, update:
 * <ul>
 *     <li>AgroalPoolVisitor.QUICK_PERF_CONNECTIONS, in the deployment module: the transformed methods call this
 *     class.</li>
 *     <li>QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS, in quick-perf-sql-annotations, which does not depend on this
 *     module. ClassPath detects quick-perf-sql-quarkus with it, which selects the Quarkus messages of a test recording
 *     no SQL execution, and QuickPerfStackTraceTraceFilter hides this class from the stack traces of
 *     <code>@ProfileConnection</code>. The tests of these two classes use the constant.</li>
 * </ul>
 * QuickPerfConnectionsNameTest, in the deployment module, checks that both name this class.
 */
public final class QuickPerfConnections {

    // Wraps no data source: it only proxies the connections of the pool
    private static final QuickPerfProxyDataSource PROXY_DATA_SOURCE = buildProxyDataSource();

    private QuickPerfConnections() { }

    private static QuickPerfProxyDataSource buildProxyDataSource() {
        QuickPerfProxyDataSource proxyDataSource =
                (QuickPerfProxyDataSource) QuickPerfSqlDataSourceBuilder.aDataSourceBuilder().buildProxy(null);
        if (HttpRequestListener.canFindTheRequests()) {
            proxyDataSource.addListener(new HttpRequestListener());
        }
        return proxyDataSource;
    }

    public static Connection proxy(Connection connection) {
        return PROXY_DATA_SOURCE.proxy(connection);
    }

}
