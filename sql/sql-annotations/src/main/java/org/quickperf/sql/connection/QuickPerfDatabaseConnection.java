/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import java.sql.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

public class QuickPerfDatabaseConnection implements Connection {

    // In the toString() of a connection of LazyConnectionDataSourceProxy or TransactionAwareDataSourceProxy that has not
    // taken its target connection. The complete texts of Spring: a connection taken from a pool can also name its data
    // source. The older versions of Spring write two spaces before "from".
    private static final List<String> SPRING_CONNECTIONS_WITHOUT_TARGET = Arrays.asList(
              "Lazy Connection proxy for target DataSource ["
            , "Transaction-aware proxy for target Connection from DataSource ["
            , "Transaction-aware proxy for target Connection  from DataSource ["
    );

    final Connection delegate;

    private Collection<ConnectionListener> connectionListeners;

    // Written by the thread closing the connection, which can be another one than the thread of the test
    private volatile boolean closeCalled;

    // Written by the thread using the connection, which can also be another one
    private volatile boolean used;

    // Reading the isolation level, the catalog or the schema is a use if no commit or rollback follows: Spring can take
    // a connection just for that. jOOQ and Hibernate can read one of them in each transaction, even without SQL.
    private volatile boolean propertyReadOutsideTransaction;

    private QuickPerfDatabaseConnection(Connection connection) {
        this.delegate = connection;
    }

    public static QuickPerfDatabaseConnection buildFrom(Connection connection) {
        QuickPerfDatabaseConnection quickPerfDatabaseConnection = new QuickPerfDatabaseConnection(connection);
        quickPerfDatabaseConnection.connectionListeners =
                ConnectionListenerRegistry.INSTANCE.getConnectionListeners();
        return quickPerfDatabaseConnection;
    }

    public void theDatasourceGetsTheConnection() {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.theDatasourceGetsTheConnection(this);
        }
    }

    public void theDatasourceGetsTheConnectionWithUserNameAndPassword() {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.theDatasourceGetsTheConnectionWithUserNameAndPassword(this);
        }
    }

    @Override
    public Statement createStatement() throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createStatement(this);
        }
        return delegate.createStatement();
    }

    @Override
    public PreparedStatement prepareStatement(String sql) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql);
        }
        return delegate.prepareStatement(sql);
    }

    @Override
    public CallableStatement prepareCall(String sql) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareCall(this, sql);
        }
        return delegate.prepareCall(sql);
    }

    @Override
    public String nativeSQL(String sql) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.nativeSQL(this, sql);
        }
        return delegate.nativeSQL(sql);
    }

    @Override
    public void setAutoCommit(boolean autoCommit) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setAutoCommit(this, autoCommit);
        }
        delegate.setAutoCommit(autoCommit);
    }

    @Override
    public boolean getAutoCommit() throws SQLException {
        return delegate.getAutoCommit();
    }

    @Override
    public void commit() throws SQLException {
        propertyReadOutsideTransaction = false;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.commit(this);
        }
        delegate.commit();
    }

    @Override
    public void rollback() throws SQLException {
        propertyReadOutsideTransaction = false;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.rollback(this);
        }
        delegate.rollback();
    }

    @Override
    public void close() throws SQLException {
        closeCalled = true;
        try {
            for (ConnectionListener connectionListener : connectionListeners) {
                connectionListener.close(this);
            }
        } finally {
            // Even if a listener fails, the connection must go back to the pool
            delegate.close();
        }
    }

    @Override
    public boolean isClosed() throws SQLException {
        return delegate.isClosed();
    }

    /**
     * Unlike {@link #isClosed()}, does not depend on the wrapped connection: a data source can ignore the calls to
     * {@code close()}, to share one connection for example.
     */
    boolean isCloseCalled() {
        return closeCalled;
    }

    boolean isUnused() {
        return !used && !propertyReadOutsideTransaction && !isASpringConnectionWithoutTarget();
    }

    private boolean isASpringConnectionWithoutTarget() {
        try {
            String description = delegate.toString();
            for (String springConnectionWithoutTarget : SPRING_CONNECTIONS_WITHOUT_TARGET) {
                if (description.contains(springConnectionWithoutTarget)) {
                    return true;
                }
            }
            return false;
        } catch (RuntimeException e) {
            // The toString() of a driver or of a connection pool can fail
            return false;
        }
    }

    @Override
    public DatabaseMetaData getMetaData() throws SQLException {
        used = true;
        return delegate.getMetaData();
    }

    @Override
    public void setReadOnly(boolean readOnly) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setReadOnly(this, readOnly);
        }
        delegate.setReadOnly(readOnly);
    }

    @Override
    public boolean isReadOnly() throws SQLException {
        return delegate.isReadOnly();
    }

    @Override
    public void setCatalog(String catalog) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setCatalog(this, catalog);
        }
        delegate.setCatalog(catalog);
    }

    @Override
    public String getCatalog() throws SQLException {
        propertyReadOutsideTransaction = true;
        return delegate.getCatalog();
    }

    @Override
    public void setTransactionIsolation(int level) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setTransactionIsolation(this, level);
        }
        delegate.setTransactionIsolation(level);
    }

    @Override
    public int getTransactionIsolation() throws SQLException {
        propertyReadOutsideTransaction = true;
        return delegate.getTransactionIsolation();
    }

    @Override
    public SQLWarning getWarnings() throws SQLException {
        return delegate.getWarnings();
    }

    @Override
    public void clearWarnings() throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.clearWarnings(this);
        }
        delegate.clearWarnings();
    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createStatement(this, resultSetType, resultSetConcurrency);
        }
        return delegate.createStatement(resultSetType, resultSetConcurrency);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql, resultSetType, resultSetConcurrency);
        }
        return delegate.prepareStatement(sql, resultSetType, resultSetConcurrency);
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareCall(this, sql, resultSetType, resultSetConcurrency);
        }
        return delegate.prepareCall(sql, resultSetType, resultSetConcurrency);
    }

    @Override
    public Map<String, Class<?>> getTypeMap() throws SQLException {
        return delegate.getTypeMap();
    }

    @SuppressWarnings("unchecked")
    @Override
    public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setTypeMap(this, map);
        }
        delegate.setTypeMap(map);
    }

    @Override
    public void setHoldability(int holdability) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setHoldability(this, holdability);
        }
        delegate.setHoldability(holdability);
    }

    @Override
    public int getHoldability() throws SQLException {
        return delegate.getHoldability();
    }

    @Override
    public Savepoint setSavepoint() throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setSavepoint(this);
        }
        return delegate.setSavepoint();
    }

    @Override
    public Savepoint setSavepoint(String name) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setSavepoint(this, name);
        }
        return delegate.setSavepoint(name);
    }

    @Override
    public void rollback(Savepoint savepoint) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.rollback(this, savepoint);
        }
        delegate.rollback(savepoint);
    }

    @Override
    public void releaseSavepoint(Savepoint savepoint) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.releaseSavepoint(this, savepoint);
        }
        delegate.releaseSavepoint(savepoint);
    }

    @Override
    public Statement createStatement(int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createStatement(this, resultSetType, resultSetConcurrency, resultSetHoldability);
        }
        return delegate.createStatement(resultSetType, resultSetConcurrency, resultSetHoldability) ;
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }
        return delegate.prepareStatement(sql, resultSetType, resultSetConcurrency, resultSetHoldability) ;
    }

    @Override
    public CallableStatement prepareCall(String sql, int resultSetType, int resultSetConcurrency, int resultSetHoldability) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareCall(this, sql, resultSetType, resultSetConcurrency, resultSetHoldability);
        }
        return delegate.prepareCall(sql, resultSetType, resultSetConcurrency, resultSetHoldability) ;
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int autoGeneratedKeys) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql, autoGeneratedKeys);
        }
        return delegate.prepareStatement(sql, autoGeneratedKeys);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, int[] columnIndexes) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql, columnIndexes);
        }
        return delegate.prepareStatement(sql, columnIndexes);
    }

    @Override
    public PreparedStatement prepareStatement(String sql, String[] columnNames) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.prepareStatement(this, sql, columnNames);
        }
        return delegate.prepareStatement(sql, columnNames);
    }

    @Override
    public Clob createClob() throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createClob(this);
        }
        return delegate.createClob();
    }

    @Override
    public Blob createBlob() throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createBlob(this);
        }
        return delegate.createBlob();
    }

    @Override
    public NClob createNClob() throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createNClob(this);
        }
        return delegate.createNClob();
    }

    @Override
    public SQLXML createSQLXML() throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createSQLXML(this);
        }
        return delegate.createSQLXML();
    }

    @Override
    public boolean isValid(int timeout) throws SQLException {
        used = true;
        return delegate.isValid(timeout);
    }

    @Override
    public void setClientInfo(String name, String value) throws SQLClientInfoException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setClientInfo(this, name, value);
        }
        delegate.setClientInfo(name, value);
    }

    @Override
    public void setClientInfo(Properties properties) throws SQLClientInfoException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setClientInfo(this, properties);
        }
        delegate.setClientInfo(properties);
    }

    @Override
    public String getClientInfo(String name) throws SQLException {
        return delegate.getClientInfo(name);
    }

    @Override
    public Properties getClientInfo() throws SQLException {
        return delegate.getClientInfo();
    }

    @Override
    public Array createArrayOf(String typeName, Object[] elements) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createArrayOf(this, typeName, elements);
        }
        return delegate.createArrayOf(typeName, elements);
    }

    @Override
    public Struct createStruct(String typeName, Object[] attributes) throws SQLException {
        used = true;
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.createStruct(this, typeName, attributes);
        }
        return delegate.createStruct(typeName, attributes);
    }

    @Override
    public void setSchema(String schema) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setSchema(this, schema);
        }
        delegate.setSchema(schema);
    }

    @Override
    public String getSchema() throws SQLException {
        propertyReadOutsideTransaction = true;
        return delegate.getSchema();
    }

    @Override
    public void abort(Executor executor) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.abort(this, executor);
        }
        delegate.abort(executor);
    }

    @Override
    public void setNetworkTimeout(Executor executor, int milliseconds) throws SQLException {
        for (ConnectionListener connectionListener : connectionListeners) {
            connectionListener.setNetworkTimeout(this, executor, milliseconds);
        }
        delegate.setNetworkTimeout(executor, milliseconds);
    }

    @Override
    public int getNetworkTimeout() throws SQLException {
        return delegate.getNetworkTimeout();
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        used = true;
        return delegate.unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return delegate.isWrapperFor(iface);
    }

}
