/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

import org.junit.Test;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.sql.connection.ProfilingParamsExtractor;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Abridged stack traces of @ProfileConnection, captured with Quarkus 3.8 and JDK 17 unless stated otherwise
public class QuarkusTestStackTraceFilterTest {

    // Top of the stack trace of the getConnection() event of a connection of an Agroal pool, proxied by the QuickPerf
    // extension of Quarkus when the pool hands it over
    private static final StackTraceElement[] QUICKPERF_ELEMENTS = {
            new StackTraceElement("java.lang.Thread", "getStackTrace", "Thread.java", 1610),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "findCurrentStackTrace", "ConnectionProfiler.java", 72),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "printStackTrace", "ConnectionProfiler.java", 64),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "profile", "ConnectionProfiler.java", 51),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionEventsProfiler", "theDatasourceGetsTheConnection", "ConnectionEventsProfiler.java", 51),
            new StackTraceElement("org.quickperf.sql.connection.QuickPerfDatabaseConnection", "theDatasourceGetsTheConnection", "QuickPerfDatabaseConnection.java", 40),
            new StackTraceElement("org.quickperf.sql.config.library.QuickPerfProxyDataSource", "proxy", "QuickPerfProxyDataSource.java", 70),
            new StackTraceElement("org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder", "proxyConnection", "QuickPerfSqlDataSourceBuilder.java", 66),
            new StackTraceElement(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS, "proxy", "QuickPerfConnections.java", 42)
    };

    // The application gets a connection from the injected data source: the Agroal pool, through its client proxy
    private static final StackTraceElement[] APPLICATION_ELEMENTS = {
            new StackTraceElement("io.agroal.pool.DataSource", "getConnection", "DataSource.java", 86),
            new StackTraceElement("io.agroal.api.AgroalDataSource_sqqLi56D50iCdXmOjyjPSAxbLu0_Synthetic_ClientProxy", "getConnection", null, -1),
            new StackTraceElement("org.example.PlayerRepository", "findPlayers", "PlayerRepository.java", 31)
    };

    private static final StackTraceElement TEST_METHOD_ELEMENT
            = new StackTraceElement("org.example.PlayerRepositoryTest", "should_find_players", "PlayerRepositoryTest.java", 42);

    // The extension of @QuarkusTest calls the test method by reflection, and JUnit calls the extension
    private static final StackTraceElement[] QUARKUS_TEST_EXTENSION_ELEMENTS = {
            new StackTraceElement("jdk.internal.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("jdk.internal.reflect.NativeMethodAccessorImpl", "invoke", "NativeMethodAccessorImpl.java", 77),
            new StackTraceElement("jdk.internal.reflect.DelegatingMethodAccessorImpl", "invoke", "DelegatingMethodAccessorImpl.java", 43),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 568),
            new StackTraceElement("io.quarkus.test.junit.QuarkusTestExtension", "runExtensionMethod", "QuarkusTestExtension.java", 1013),
            new StackTraceElement("io.quarkus.test.junit.QuarkusTestExtension", "interceptTestMethod", "QuarkusTestExtension.java", 827),
            new StackTraceElement("org.junit.jupiter.engine.execution.InterceptingExecutableInvoker$ReflectiveInterceptorCall", "lambda$ofVoidMethod$0", "InterceptingExecutableInvoker.java", 103),
            new StackTraceElement("org.junit.jupiter.engine.execution.InterceptingExecutableInvoker", "lambda$invoke$0", "InterceptingExecutableInvoker.java", 93),
            new StackTraceElement("org.junit.jupiter.engine.execution.InvocationInterceptorChain$InterceptedInvocation", "proceed", "InvocationInterceptorChain.java", 106),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "executeTestMethodAndRecordPerformanceInSameJvm", "QuickPerfTestExtension.java", 472),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 283),
            new StackTraceElement("org.junit.jupiter.engine.execution.InterceptingExecutableInvoker", "invoke", "InterceptingExecutableInvoker.java", 86),
            new StackTraceElement("org.junit.jupiter.engine.descriptor.TestMethodTestDescriptor", "invokeTestMethod", "TestMethodTestDescriptor.java", 217),
            new StackTraceElement("org.junit.platform.engine.support.hierarchical.NodeTestTask", "execute", "NodeTestTask.java", 95),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 85),
            new StackTraceElement("org.apache.maven.surefire.junitplatform.JUnitPlatformProvider", "invoke", "JUnitPlatformProvider.java", 122),
            new StackTraceElement("org.apache.maven.surefire.booter.ForkedBooter", "main", "ForkedBooter.java", 495)
    };

    // A thread of the HTTP server of Quarkus, executing a REST endpoint
    private static final StackTraceElement[] HTTP_SERVER_THREAD_ELEMENTS = {
            new StackTraceElement("org.example.PlayerResource", "players", "PlayerResource.java", 32),
            new StackTraceElement("org.example.PlayerResource$quarkusrestinvoker$players_376acd915a3de331c66d45cceaa803cea5f26dc1", "invoke", null, -1),
            new StackTraceElement("org.jboss.resteasy.reactive.server.handlers.InvocationHandler", "handle", "InvocationHandler.java", 29),
            new StackTraceElement("org.jboss.threads.EnhancedQueueExecutor$ThreadBody", "run", "EnhancedQueueExecutor.java", 1538),
            new StackTraceElement("java.lang.Thread", "run", "Thread.java", 833)
    };

    @ProfileConnection(displayStackTrace = true)
    private static class ProfileConnectionWithStackTrace { }

    @Test public void
    should_end_the_stack_trace_of_a_quarkus_test_with_the_test_method() {

        // GIVEN
        StackTraceElement[] stackTrace = concat(QUICKPERF_ELEMENTS, APPLICATION_ELEMENTS
                                              , new StackTraceElement[] {TEST_METHOD_ELEMENT}
                                              , QUARKUS_TEST_EXTENSION_ELEMENTS);

        // WHEN
        StackTraceElement[] formattedStackTrace = formatWithTheConfigOfProfileConnection(stackTrace);

        // THEN
        assertThat(formattedStackTrace).containsExactly(concat(APPLICATION_ELEMENTS
                                                              , new StackTraceElement[] {TEST_METHOD_ELEMENT}));

    }

    @Test public void
    should_end_the_stack_trace_of_a_quarkus_test_with_the_test_method_with_the_reflection_of_jdk_18_and_later() {

        // GIVEN
        // From JDK 18, the reflection uses method handles (Quarkus 4.0 and JDK 21)
        StackTraceElement[] quarkusTestExtensionElements = {
                new StackTraceElement("jdk.internal.reflect.DirectMethodHandleAccessor", "invoke", "DirectMethodHandleAccessor.java", 103),
                new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 580),
                new StackTraceElement("io.quarkus.test.junit.QuarkusTestExtension", "runExtensionMethod", "QuarkusTestExtension.java", 1010),
                new StackTraceElement("io.quarkus.test.junit.QuarkusTestExtension", "interceptTestMethod", "QuarkusTestExtension.java", 857),
                new StackTraceElement("org.junit.jupiter.engine.execution.InvocationInterceptorChain$InterceptedInvocation", "proceed", "InvocationInterceptorChain.java", 99),
                new StackTraceElement("org.quickperf.junit6.PerformanceCheck", "executeAndRecord", "PerformanceCheck.java", 64),
                new StackTraceElement("org.quickperf.junit6.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 209),
                new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 137)
        };
        StackTraceElement[] stackTrace = concat(QUICKPERF_ELEMENTS, APPLICATION_ELEMENTS
                                              , new StackTraceElement[] {TEST_METHOD_ELEMENT}
                                              , quarkusTestExtensionElements);

        // WHEN
        StackTraceElement[] formattedStackTrace = formatWithTheConfigOfProfileConnection(stackTrace);

        // THEN
        assertThat(formattedStackTrace).containsExactly(concat(APPLICATION_ELEMENTS
                                                              , new StackTraceElement[] {TEST_METHOD_ELEMENT}));

    }

    @Test public void
    should_not_remove_the_end_of_a_stack_trace_without_the_quarkus_test_extension() {

        // GIVEN
        StackTraceElement[] stackTrace = concat(QUICKPERF_ELEMENTS, APPLICATION_ELEMENTS, HTTP_SERVER_THREAD_ELEMENTS);

        // WHEN
        StackTraceElement[] formattedStackTrace = formatWithTheConfigOfProfileConnection(stackTrace);

        // THEN
        assertThat(formattedStackTrace).containsExactly(concat(APPLICATION_ELEMENTS, HTTP_SERVER_THREAD_ELEMENTS));

    }

    // With the stack trace filters of @ProfileConnection
    private static StackTraceElement[] formatWithTheConfigOfProfileConnection(StackTraceElement[] stackTrace) {
        ProfileConnection profileConnection = ProfileConnectionWithStackTrace.class.getAnnotation(ProfileConnection.class);
        StackTraceDisplayConfig stackTraceDisplayConfig = new ProfilingParamsExtractor().extractFrom(profileConnection)
                                                                                        .getProfilingParameters()
                                                                                        .getStackTraceDisplayConfig();
        return stackTraceDisplayConfig.format(stackTrace);
    }

    private static StackTraceElement[] concat(StackTraceElement[]... elementArrays) {
        List<StackTraceElement> elements = new ArrayList<>();
        for (StackTraceElement[] elementArray : elementArrays) {
            elements.addAll(Arrays.asList(elementArray));
        }
        return elements.toArray(new StackTraceElement[0]);
    }

}
