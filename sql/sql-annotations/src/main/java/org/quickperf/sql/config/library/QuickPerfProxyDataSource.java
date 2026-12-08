/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config.library;

import net.ttddyy.dsproxy.ConnectionInfo;
import net.ttddyy.dsproxy.proxy.ProxyConfig;
import net.ttddyy.dsproxy.proxy.ProxyJdbcObject;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.quickperf.sql.connection.QuickPerfDatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;

public class QuickPerfProxyDataSource extends ProxyDataSource {

    @Override
    public Connection getConnection() throws SQLException {
        Connection connection = super.getConnection();
        if (wrapsAQuickPerfConnection(connection)) {
            return connection;
        }
        QuickPerfDatabaseConnection connectionProxy = QuickPerfDatabaseConnection.buildFrom(connection);
        connectionProxy.theDatasourceGetsTheConnection();
        return connectionProxy;
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        Connection connection = super.getConnection(username, password);
        if (wrapsAQuickPerfConnection(connection)) {
            return connection;
        }
        QuickPerfDatabaseConnection connectionProxy = QuickPerfDatabaseConnection.buildFrom(connection);
        connectionProxy.theDatasourceGetsTheConnectionWithUserNameAndPassword();
        return connectionProxy;
    }

    /**
     * Returns the QuickPerf proxy of a connection obtained without this data source, for example from a connection
     * pool: the proxy that {@link #getConnection()} returns for a connection of the wrapped data source.
     *
     * @param connection the connection to proxy, possibly {@code null}
     * @return the QuickPerf proxy of the connection, the connection itself if it already is a QuickPerf proxy, or
     * {@code null} for a {@code null} connection
     */
    public Connection proxy(Connection connection) {
        if (connection == null || wrapsAQuickPerfConnection(connection)) {
            return connection;
        }
        // What ProxyDataSource does with the connection of the wrapped data source, except calling the method
        // listeners, which QuickPerf does not add, and retrieving the isolation level, which QuickPerf does not
        // enable: ProxyConfig.isRetrieveIsolationLevel() does not exist before datasource-proxy 1.10.
        ProxyConfig proxyConfig = getProxyConfig();
        ConnectionInfo connectionInfo = new ConnectionInfo();
        connectionInfo.setConnectionId(proxyConfig.getConnectionIdManager().getId(connection));
        connectionInfo.setDataSourceName(proxyConfig.getDataSourceName());
        Connection dataSourceProxyConnection = proxyConfig.getJdbcProxyFactory()
                                                          .createConnection(connection, connectionInfo, proxyConfig);
        QuickPerfDatabaseConnection connectionProxy = QuickPerfDatabaseConnection.buildFrom(dataSourceProxyConnection);
        connectionProxy.theDatasourceGetsTheConnection();
        return connectionProxy;
    }

    // The connection of another QuickPerf proxy, handed over by the wrapped
    // datasource: that proxy already reports the connection events.
    private static boolean wrapsAQuickPerfConnection(Connection connection) {
        Object target = connection;
        while (target instanceof ProxyJdbcObject) {
            target = ((ProxyJdbcObject) target).getTarget();
        }
        return target instanceof QuickPerfDatabaseConnection;
    }

}
