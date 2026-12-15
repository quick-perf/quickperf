/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.config;

import org.quickperf.sql.SqlFormatter;

/**
 * Specifies the formatter of the SQL queries that QuickPerf displays. To use your own formatter, implement this
 * interface in a public class of the <code>org.quickperf</code> package, with a public constructor without parameters.
 * Without such a class, QuickPerf formats the SQL queries with Hibernate if Hibernate is in the classpath, and does not
 * format them otherwise.
 */
public interface SpecifiableSqlFormatter {

    /**
     * Allows to define the formatter of the SQL queries that QuickPerf displays.
     *
     * @return the formatter of the SQL queries
     */
    SqlFormatter specifySqlFormatter();

}
