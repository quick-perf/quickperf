/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

/**
 * Names the classes of quick-perf-sql-quarkus that this module needs. quick-perf-sql-quarkus depends on this module,
 * not the reverse, so they are matched by name.
 */
public final class QuickPerfSqlQuarkus {

    /**
     * The class of the runtime module of quick-perf-sql-quarkus that proxies the connections handed out by the Agroal
     * pool. {@link org.quickperf.sql.framework.ClassPath} detects the extension with it, and
     * {@link org.quickperf.sql.connection.stack.QuickPerfStackTraceTraceFilter} hides it from the stack traces of
     * <code>@ProfileConnection</code>.
     */
    public static final String CONNECTION_PROXYING_CLASS = "org.quickperf.quarkus.sql.QuickPerfConnections";

    private QuickPerfSqlQuarkus() { }

}
