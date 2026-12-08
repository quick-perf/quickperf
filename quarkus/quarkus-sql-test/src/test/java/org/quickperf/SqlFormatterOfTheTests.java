/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import org.quickperf.sql.SqlFormatter;
import org.quickperf.sql.config.SpecifiableSqlFormatter;

/**
 * The SQL formatter of the user: QuickPerf finds this class in the org.quickperf package, as the class specifying the
 * annotations with a global scope.
 */
public class SqlFormatterOfTheTests implements SpecifiableSqlFormatter {

    public static final String MARK = "-- formatted by the SQL formatter of the tests";

    @Override
    public SqlFormatter specifySqlFormatter() {
        return new SqlFormatter() {
            @Override
            public String formatQuery(String query) {
                return MARK + System.lineSeparator() + query;
            }
        };
    }

}
