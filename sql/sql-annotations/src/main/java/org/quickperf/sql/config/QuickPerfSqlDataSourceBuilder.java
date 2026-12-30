/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import net.ttddyy.dsproxy.listener.ChainListener;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;

import javax.sql.DataSource;
import java.util.concurrent.CopyOnWriteArrayList;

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

        QuickPerfProxyDataSource proxyDataSource = new QuickPerfProxyDataSource();

        // With a proxy shared by several Spring contexts, a context that starts adds a listener while a test can send SQL
        proxyDataSource.getProxyConfig().getQueryListener().setListeners(new CopyOnWriteArrayList<QueryExecutionListener>());

        ChainListener chainListener = new ChainListener();

        DataSourceQuickPerfListener dataSourceQuickPerfListener = new DataSourceQuickPerfListener();
        chainListener.addListener(dataSourceQuickPerfListener);

        proxyDataSource.addListener(chainListener);

        proxyDataSource.setDataSource(dataSource);

        return proxyDataSource;

    }

}
