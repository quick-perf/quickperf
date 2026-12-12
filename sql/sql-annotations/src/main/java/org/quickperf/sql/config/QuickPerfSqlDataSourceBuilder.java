/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import net.ttddyy.dsproxy.listener.ChainListener;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;

import javax.sql.DataSource;

public class QuickPerfSqlDataSourceBuilder {

    public static QuickPerfSqlDataSourceBuilder aDataSourceBuilder() {
        return new QuickPerfSqlDataSourceBuilder();
    }

    private QuickPerfSqlDataSourceBuilder() {}

    public ProxyDataSource buildProxy(DataSource dataSource) {

        QuickPerfProxyDataSource proxyDataSource = new QuickPerfProxyDataSource();

        ChainListener chainListener = new ChainListener();

        DataSourceQuickPerfListener dataSourceQuickPerfListener = new DataSourceQuickPerfListener();
        chainListener.addListener(dataSourceQuickPerfListener);

        proxyDataSource.addListener(chainListener);

        proxyDataSource.setDataSource(dataSource);

        return proxyDataSource;

    }

}
