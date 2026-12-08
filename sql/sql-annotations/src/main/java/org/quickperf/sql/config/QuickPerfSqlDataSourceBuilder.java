/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import net.ttddyy.dsproxy.listener.ChainListener;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * Builds a proxy of a {@link DataSource}. QuickPerf records the SQL executions and the connection events of the proxy
 * for the SQL annotations. Use the proxy in place of the data source, for example:
 * <pre>
 * ProxyDataSource proxyDataSource = QuickPerfSqlDataSourceBuilder.aDataSourceBuilder().buildProxy(dataSource);
 * </pre>
 */
public class QuickPerfSqlDataSourceBuilder {

    /**
     * Creates a builder of data source proxies.
     *
     * @return a new builder
     */
    public static QuickPerfSqlDataSourceBuilder aDataSourceBuilder() {
        return new QuickPerfSqlDataSourceBuilder();
    }

    private QuickPerfSqlDataSourceBuilder() {}

    /**
     * Builds a proxy of the given data source, recording its SQL executions and its connection events for QuickPerf.
     *
     * @param dataSource the data source to proxy
     * @return the proxy of the data source
     */
    // Declared to return a ProxyDataSource, as the code compiled against the previous versions expects.
    public ProxyDataSource buildProxy(DataSource dataSource) {
        return buildQuickPerfProxy(dataSource);
    }

    private QuickPerfProxyDataSource buildQuickPerfProxy(DataSource dataSource) {

        QuickPerfProxyDataSource proxyDataSource = new QuickPerfProxyDataSource();

        ChainListener chainListener = new ChainListener();

        DataSourceQuickPerfListener dataSourceQuickPerfListener = new DataSourceQuickPerfListener();
        chainListener.addListener(dataSourceQuickPerfListener);

        proxyDataSource.addListener(chainListener);

        proxyDataSource.setDataSource(dataSource);

        return proxyDataSource;

    }

    /**
     * Returns the QuickPerf proxy of a connection, for example of a connection that a pool hands over. The proxy
     * behaves as a connection of a data source built with {@link #buildProxy(DataSource)}: its SQL statements are
     * recorded, and getting it, using it and closing it are reported to the connection annotations, such as
     * {@code @ExpectNoConnectionLeak} and {@code @ProfileConnection}. Closing the proxy closes the connection.
     *
     * <p>Each call with a connection that is not a QuickPerf proxy reports that a connection is obtained: call this
     * method once for each connection handed over.
     *
     * @param connection the connection to proxy, possibly {@code null}
     * @return the QuickPerf proxy of the connection, the connection itself if it already is a QuickPerf proxy, or
     * {@code null} for a {@code null} connection
     */
    public static Connection proxyConnection(Connection connection) {
        return ConnectionProxyHolder.PROXY_DATA_SOURCE.proxy(connection);
    }

    private static class ConnectionProxyHolder {
        // Built on first use only, with the listeners of the data sources of buildProxy(DataSource): an outer
        // QuickPerf proxy recognizes its connections as QuickPerf ones and does not record their SQL a second time.
        // It wraps no data source, as it is never asked for a connection.
        static final QuickPerfProxyDataSource PROXY_DATA_SOURCE = aDataSourceBuilder().buildQuickPerfProxy(null);
    }

}
