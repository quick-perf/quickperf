/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class QuickPerfDatabaseConnectionTest {

    private static final List<String> METHODS_USING_THE_CONNECTION = Arrays.asList(
              "createStatement"
            , "prepareStatement"
            , "prepareCall"
            , "createArrayOf"
            , "createBlob"
            , "createClob"
            , "createNClob"
            , "createSQLXML"
            , "createStruct"
            , "getMetaData"
            , "isValid"
            , "unwrap"
    );

    private static final List<String> METHODS_READING_A_PROPERTY = Arrays.asList(
              "getTransactionIsolation"
            , "getCatalog"
            , "getSchema"
    );

    // The connections of this thread do not notify the listeners of the tests executed at the same time
    @Before
    @After
    public void clearTheListenersOfThisThread() {
        ConnectionListenerRegistry.INSTANCE.clear();
    }

    @Test public void
    should_find_the_methods_using_the_connection() throws Exception {

        for (Method method : Connection.class.getMethods()) {

            if (method.isDefault()) {
                // Not implemented by QuickPerfDatabaseConnection
                continue;
            }

            // GIVEN
            QuickPerfDatabaseConnection connection = QuickPerfDatabaseConnection.buildFrom(mock(Connection.class));

            // WHEN
            call(method, connection);

            // THEN
            boolean used =    METHODS_USING_THE_CONNECTION.contains(method.getName())
                           || METHODS_READING_A_PROPERTY.contains(method.getName());
            assertThat(connection.isUnused()).as(method.toString()).isEqualTo(!used);

        }

    }

    @Test public void
    should_not_consider_a_transaction_only_reading_a_property_as_a_use() throws Exception {

        for (String methodReadingAProperty : METHODS_READING_A_PROPERTY) {
            for (String endOfTransaction : Arrays.asList("commit", "rollback")) {

                // GIVEN
                QuickPerfDatabaseConnection connection = QuickPerfDatabaseConnection.buildFrom(mock(Connection.class));

                // WHEN
                call(Connection.class.getMethod(methodReadingAProperty), connection);
                call(Connection.class.getMethod(endOfTransaction), connection);

                // THEN
                assertThat(connection.isUnused()).as(methodReadingAProperty + ", " + endOfTransaction).isTrue();

            }
        }

    }

    @Test public void
    should_not_consider_a_spring_connection_without_target_as_unused() {

        // The older versions of Spring write two spaces before "from"
        for (String description : Arrays.asList(
                  "Lazy Connection proxy for target DataSource [HikariDataSource (HikariPool-1)]"
                , "Transaction-aware proxy for target Connection  from DataSource [HikariDataSource (HikariPool-1)]"
                , "Transaction-aware proxy for target Connection from DataSource [HikariDataSource (HikariPool-1)]")) {
            assertThat(connectionDescribedBy(description).isUnused()).as(description).isFalse();
        }

    }

    @Test public void
    should_consider_a_connection_taken_from_a_pool_as_unused_whatever_its_description() {

        for (String description : Arrays.asList(
                  "Transaction-aware proxy for target Connection [HikariProxyConnection@1 wrapping conn0]"
                , "Transaction-aware proxy for target Connection [Connection from DataSource [orders]]"
                , "Connection from DataSource [orders]"
                , "Connection proxy for target DataSource [orders]")) {
            assertThat(connectionDescribedBy(description).isUnused()).as(description).isTrue();
        }

    }

    private static QuickPerfDatabaseConnection connectionDescribedBy(String description) {
        Connection connection = mock(Connection.class);
        when(connection.toString()).thenReturn(description);
        return QuickPerfDatabaseConnection.buildFrom(connection);
    }

    @Test public void
    should_close_the_wrapped_connection_if_its_description_fails() throws SQLException {

        // GIVEN
        Connection wrappedConnection = mock(Connection.class);
        when(wrappedConnection.toString()).thenThrow(new IllegalStateException());
        QuickPerfDatabaseConnection connection = obtainConnection(wrappedConnection, new UnusedConnectionListener());

        // WHEN
        connection.close();

        // THEN
        verify(wrappedConnection).close();
        assertThat(connection.isUnused()).isTrue();

    }

    @Test public void
    should_close_the_wrapped_connection_if_a_listener_fails() throws SQLException {

        // GIVEN
        Connection wrappedConnection = mock(Connection.class);
        QuickPerfDatabaseConnection connection = obtainConnection(wrappedConnection, new ConnectionListener() {
            @Override
            public void close(Connection connection) {
                throw new IllegalStateException();
            }
        });

        // WHEN
        try {
            connection.close();
        } catch (IllegalStateException failureOfTheListener) {
            // Only the wrapped connection matters here
        }

        // THEN
        verify(wrappedConnection).close();

    }

    private static QuickPerfDatabaseConnection obtainConnection(Connection wrappedConnection, ConnectionListener listener) {
        // Only for this thread: the other tests can use connections at the same time
        ConnectionListenerRegistry.INSTANCE.addToListenersOfCurrentThread(listener);
        QuickPerfDatabaseConnection connection = QuickPerfDatabaseConnection.buildFrom(wrappedConnection);
        connection.theDatasourceGetsTheConnection();
        return connection;
    }

    private static void call(Method method, Connection connection) throws ReflectiveOperationException {
        Class<?>[] parameterTypes = method.getParameterTypes();
        Object[] parameters = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (parameterTypes[i] == int.class) {
                parameters[i] = 0;
            } else if (parameterTypes[i] == boolean.class) {
                parameters[i] = false;
            }
        }
        method.invoke(connection, parameters);
    }

}
