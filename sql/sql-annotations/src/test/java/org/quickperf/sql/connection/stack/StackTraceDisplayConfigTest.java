/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

import org.junit.Test;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class StackTraceDisplayConfigTest {

    // Top of the stack trace of Connection.prepareStatement(String), with Java 8 element names
    private static final StackTraceElement[] QUICKPERF_ELEMENTS = {
            new StackTraceElement("java.lang.Thread", "getStackTrace", "Thread.java", 1559),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "findCurrentStackTrace", "ConnectionProfiler.java", 72),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "printStackTrace", "ConnectionProfiler.java", 64),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "profile", "ConnectionProfiler.java", 51),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionEventsProfiler", "profileForTraceLevel", "ConnectionEventsProfiler.java", 74),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionEventsProfiler", "prepareStatement", "ConnectionEventsProfiler.java", 84),
            new StackTraceElement("org.quickperf.sql.connection.QuickPerfDatabaseConnection", "prepareStatement", "QuickPerfDatabaseConnection.java", 61)
    };

    private static final StackTraceElement REPOSITORY_ELEMENT
            = new StackTraceElement("org.example.BookRepository", "findAll", "BookRepository.java", 31);

    private static final StackTraceElement SERVICE_ELEMENT
            = new StackTraceElement("org.example.BookService", "findBooks", "BookService.java", 24);

    private static final StackTraceElement TEST_METHOD_ELEMENT
            = new StackTraceElement("org.example.BookServiceTest", "should_find_books", "BookServiceTest.java", 42);

    // Simplified Java 8 stack trace of Connection.prepareStatement(String) called from a JUnit 5 test method
    private static final StackTraceElement[] JUNIT5_STACK_TRACE = concat(QUICKPERF_ELEMENTS, new StackTraceElement[] {
            REPOSITORY_ELEMENT,
            SERVICE_ELEMENT,
            TEST_METHOD_ELEMENT,
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke", "NativeMethodAccessorImpl.java", 62),
            new StackTraceElement("sun.reflect.DelegatingMethodAccessorImpl", "invoke", "DelegatingMethodAccessorImpl.java", 43),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.junit.jupiter.engine.execution.MethodInvocation", "proceed", "MethodInvocation.java", 60),
            new StackTraceElement("org.junit.jupiter.engine.execution.InvocationInterceptorChain$ValidatingInvocation", "proceed", "InvocationInterceptorChain.java", 131),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 141),
            new StackTraceElement("org.junit.jupiter.engine.execution.ExecutableInvoker", "invoke", "ExecutableInvoker.java", 115),
            new StackTraceElement("org.junit.jupiter.engine.descriptor.TestMethodTestDescriptor", "invokeTestMethod", "TestMethodTestDescriptor.java", 208),
            new StackTraceElement("org.junit.jupiter.engine.descriptor.TestMethodTestDescriptor", "execute", "TestMethodTestDescriptor.java", 137),
            new StackTraceElement("org.junit.platform.engine.support.hierarchical.NodeTestTask", "executeRecursively", "NodeTestTask.java", 151),
            new StackTraceElement("org.junit.platform.engine.support.hierarchical.NodeTestTask", "execute", "NodeTestTask.java", 95),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 248),
            new StackTraceElement("org.apache.maven.surefire.junitplatform.JUnitPlatformProvider", "invoke", "JUnitPlatformProvider.java", 142),
            new StackTraceElement("org.apache.maven.surefire.booter.ForkedBooter", "main", "ForkedBooter.java", 418)
    });

    private static final StackTraceElement[] THREAD_POOL_ELEMENTS = {
            REPOSITORY_ELEMENT,
            new StackTraceElement("org.example.BookExportTask", "run", "BookExportTask.java", 18),
            new StackTraceElement("java.util.concurrent.ThreadPoolExecutor", "runWorker", "ThreadPoolExecutor.java", 1149),
            new StackTraceElement("java.util.concurrent.ThreadPoolExecutor$Worker", "run", "ThreadPoolExecutor.java", 624),
            new StackTraceElement("java.lang.Thread", "run", "Thread.java", 748)
    };

    // Java 8 stack trace of Connection.prepareStatement(String) called from a thread pool, without test framework elements
    private static final StackTraceElement[] THREAD_POOL_STACK_TRACE = concat(QUICKPERF_ELEMENTS, THREAD_POOL_ELEMENTS);

    @Test public void
    should_limit_the_filtered_stack_trace_to_the_stack_depth() {

        // GIVEN
        StackTrace.StackDepth stackDepth = new StackTrace.StackDepth((short) 2);
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(stackDepth);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(JUNIT5_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(REPOSITORY_ELEMENT, SERVICE_ELEMENT);

    }

    @Test public void
    should_not_display_the_filtered_stack_trace_elements_if_the_stack_depth_is_greater_than_the_number_of_remaining_elements() {

        // GIVEN
        StackTrace.StackDepth stackDepth = new StackTrace.StackDepth((short) 5);
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(stackDepth);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(JUNIT5_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(REPOSITORY_ELEMENT, SERVICE_ELEMENT, TEST_METHOD_ELEMENT);

    }

    @Test public void
    should_not_display_null_elements_if_the_stack_depth_goes_beyond_the_end_of_the_stack_trace() {

        // GIVEN
        StackTrace.StackDepth stackDepth = new StackTrace.StackDepth((short) 8);
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(stackDepth);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(THREAD_POOL_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(THREAD_POOL_ELEMENTS);

    }

    @Test public void
    should_display_all_the_remaining_elements_of_the_filtered_stack_trace_if_the_stack_depth_is_not_limited() {

        // GIVEN
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(StackTrace.StackDepth.ALL);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(JUNIT5_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(REPOSITORY_ELEMENT, SERVICE_ELEMENT, TEST_METHOD_ELEMENT);

    }

    // Simplified Java 8 stack trace of Connection.prepareStatement(String) called through two nested QuickPerf proxies:
    // the inner QuickPerfDatabaseConnection is called by the connection proxy of the outer QuickPerf proxy
    private static final StackTraceElement[] NESTED_PROXIES_STACK_TRACE = concat(QUICKPERF_ELEMENTS, new StackTraceElement[] {
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke", "NativeMethodAccessorImpl.java", 62),
            new StackTraceElement("sun.reflect.DelegatingMethodAccessorImpl", "invoke", "DelegatingMethodAccessorImpl.java", 43),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("net.ttddyy.dsproxy.proxy.ProxyLogicSupport", "proceedExecution", "ProxyLogicSupport.java", 72),
            new StackTraceElement("net.ttddyy.dsproxy.proxy.ConnectionProxyLogic", "performProxyLogic", "ConnectionProxyLogic.java", 69),
            new StackTraceElement("net.ttddyy.dsproxy.proxy.ProxyLogicSupport", "proceedMethodExecution", "ProxyLogicSupport.java", 103),
            new StackTraceElement("net.ttddyy.dsproxy.proxy.ConnectionProxyLogic", "invoke", "ConnectionProxyLogic.java", 33),
            new StackTraceElement("net.ttddyy.dsproxy.proxy.jdk.ConnectionInvocationHandler", "invoke", "ConnectionInvocationHandler.java", 25),
            new StackTraceElement("com.sun.proxy.$Proxy12", "prepareStatement", null, -1),
            REPOSITORY_ELEMENT,
            SERVICE_ELEMENT,
            TEST_METHOD_ELEMENT,
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 141),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 248)
    });

    @Test public void
    should_not_display_the_proxy_elements_between_nested_quickperf_proxies() {

        // GIVEN
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(StackTrace.StackDepth.ALL);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(NESTED_PROXIES_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(REPOSITORY_ELEMENT, SERVICE_ELEMENT, TEST_METHOD_ELEMENT);

    }

    private static final StackTraceElement AGROAL_POOL_ELEMENT
            = new StackTraceElement("io.agroal.pool.DataSource", "getConnection", "DataSource.java", 89);

    // Simplified Java 8 stack trace of the getConnection() event of a connection of the Agroal pool, proxied by the
    // QuickPerf extension of Quarkus when the pool hands it over
    private static final StackTraceElement[] PROXIED_POOL_CONNECTION_STACK_TRACE = {
            new StackTraceElement("java.lang.Thread", "getStackTrace", "Thread.java", 1559),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "findCurrentStackTrace", "ConnectionProfiler.java", 72),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "printStackTrace", "ConnectionProfiler.java", 64),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionProfiler", "profile", "ConnectionProfiler.java", 51),
            new StackTraceElement("org.quickperf.sql.connection.ConnectionEventsProfiler", "theDatasourceGetsTheConnection", "ConnectionEventsProfiler.java", 51),
            new StackTraceElement("org.quickperf.sql.connection.QuickPerfDatabaseConnection", "theDatasourceGetsTheConnection", "QuickPerfDatabaseConnection.java", 40),
            new StackTraceElement("org.quickperf.sql.config.library.QuickPerfProxyDataSource", "proxy", "QuickPerfProxyDataSource.java", 72),
            new StackTraceElement("org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder", "proxyConnection", "QuickPerfSqlDataSourceBuilder.java", 66),
            new StackTraceElement(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS, "proxy", "QuickPerfConnections.java", 31),
            AGROAL_POOL_ELEMENT,
            REPOSITORY_ELEMENT,
            SERVICE_ELEMENT,
            TEST_METHOD_ELEMENT,
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 141),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 248)
    };

    @Test public void
    should_not_display_the_quickperf_elements_proxying_a_connection_of_a_pool() {

        // GIVEN
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(StackTrace.StackDepth.ALL);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(PROXIED_POOL_CONNECTION_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(AGROAL_POOL_ELEMENT, REPOSITORY_ELEMENT, SERVICE_ELEMENT, TEST_METHOD_ELEMENT);

    }

    private static final StackTraceElement TEST_METHOD_ELEMENT_IN_THE_QUARKUS_EXTENSION_PACKAGE
            = new StackTraceElement(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS + "Test", "should_profile_the_connection", "QuickPerfConnectionsTest.java", 42);

    // Simplified Java 8 stack trace of Connection.prepareStatement(String) called by a test method of the package of the
    // QuickPerf extension of Quarkus, whose class name begins with the name of the class proxying the connections
    private static final StackTraceElement[] QUARKUS_EXTENSION_TEST_STACK_TRACE = concat(QUICKPERF_ELEMENTS, new StackTraceElement[] {
            TEST_METHOD_ELEMENT_IN_THE_QUARKUS_EXTENSION_PACKAGE,
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 141),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 248)
    });

    @Test public void
    should_display_the_elements_of_another_class_of_the_quarkus_extension_package() {

        // GIVEN
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(StackTrace.StackDepth.ALL);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(QUARKUS_EXTENSION_TEST_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(TEST_METHOD_ELEMENT_IN_THE_QUARKUS_EXTENSION_PACKAGE);

    }

    // Simplified Java 8 stack trace of Connection.prepareStatement(String) called by reflection with the JUnit 5 utilities
    private static final StackTraceElement[] JUNIT5_REFLECTIVE_CALL_STACK_TRACE = concat(QUICKPERF_ELEMENTS, new StackTraceElement[] {
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke", "NativeMethodAccessorImpl.java", 62),
            new StackTraceElement("sun.reflect.DelegatingMethodAccessorImpl", "invoke", "DelegatingMethodAccessorImpl.java", 43),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.junit.platform.commons.support.ReflectionSupport", "invokeMethod", "ReflectionSupport.java", 198),
            TEST_METHOD_ELEMENT,
            new StackTraceElement("sun.reflect.NativeMethodAccessorImpl", "invoke0", null, -2),
            new StackTraceElement("java.lang.reflect.Method", "invoke", "Method.java", 498),
            new StackTraceElement("org.junit.platform.commons.util.ReflectionUtils", "invokeMethod", "ReflectionUtils.java", 686),
            new StackTraceElement("org.quickperf.junit5.QuickPerfTestExtension", "interceptTestMethod", "QuickPerfTestExtension.java", 141),
            new StackTraceElement("org.junit.platform.launcher.core.DefaultLauncher", "execute", "DefaultLauncher.java", 248)
    });

    @Test public void
    should_not_display_any_element_if_the_filters_cross() {

        // GIVEN
        StackTraceDisplayConfig stackTraceDisplayConfig = buildConfigFilteringStackTrace(StackTrace.StackDepth.ALL);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(JUNIT5_REFLECTIVE_CALL_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).isEmpty();

    }

    @Test public void
    should_limit_the_unfiltered_stack_trace_to_the_stack_depth() {

        // GIVEN
        StackTrace.StackDepth stackDepth = new StackTrace.StackDepth((short) 5);
        List<StackTraceFilter> noStackTraceFilter = Collections.emptyList();
        StackTraceDisplayConfig stackTraceDisplayConfig = StackTraceDisplayConfig.of(stackDepth, noStackTraceFilter);

        // WHEN
        StackTraceElement[] formattedStackTrace = stackTraceDisplayConfig.format(JUNIT5_STACK_TRACE);

        // THEN
        assertThat(formattedStackTrace).containsExactly(Arrays.copyOfRange(JUNIT5_STACK_TRACE, 0, 5));

    }

    private static StackTraceDisplayConfig buildConfigFilteringStackTrace(StackTrace.StackDepth stackDepth) {
        List<StackTraceFilter> stackTraceFilters = Arrays.<StackTraceFilter>asList( QuickPerfStackTraceTraceFilter.INSTANCE
                                                                                  , JUnit4StackTraceFilter.INSTANCE
                                                                                  , JUnit5StackTraceFilter.INSTANCE
                                                                                  , TestNGStackTraceFilter.INSTANCE);
        return StackTraceDisplayConfig.of(stackDepth, stackTraceFilters);
    }

    private static StackTraceElement[] concat(StackTraceElement[] firstElements, StackTraceElement[] lastElements) {
        List<StackTraceElement> elements = new ArrayList<>(Arrays.asList(firstElements));
        elements.addAll(Arrays.asList(lastElements));
        return elements.toArray(new StackTraceElement[0]);
    }

}
