/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import org.quickperf.sql.IgnoredTables;

/**
 * The statements ignored by the check of JDBC batching: the ones on the {@link IgnoredTables}, and the ones on the tables
 * where Hibernate keeps the next free ids, for a database without sequences.
 */
class IgnoredStatements {

    // The last two are the columns of the oldest generators of Hibernate
    private static final String[] NEXT_ID_COLUMNS = {"next_val", "sequence_next_hi_value", "next_hi"};

    private final IgnoredTables ignoredTables;

    IgnoredStatements(String... tablesOfTheTest) {
        this.ignoredTables = new IgnoredTables(tablesOfTheTest);
    }

    boolean contain(String sql) {
        if (hasANextIdColumn(sql)) {
            return true;
        }
        String table = tableOf(sql);
        return table != null && ignoredTables.contain(table);
    }

    private static boolean hasANextIdColumn(String sql) {
        SqlTokens tokens = new SqlTokens(sql);
        while (tokens.next()) {
            for (String column : NEXT_ID_COLUMNS) {
                if (tokens.isTheName(column)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** @return the table with its schema if the SQL gives it, null if the table is not found */
    private static String tableOf(String sql) {
        SqlTokens tokens = new SqlTokens(sql);
        if (tokens.skip("insert")) {
            return tokens.skip("into") ? tokens.nextNameWithItsSchema() : null;
        }
        if (tokens.skip("update")) {
            return updatedTable(tokens);
        }
        return tokens.skip("delete") ? tableOfADelete(tokens) : null;
    }

    private static String updatedTable(SqlTokens tokens) {
        String tableOrAlias = tokens.nextNameWithItsSchema();
        // Hibernate sends "update b1_0 set title=? from Book b1_0" on SQL Server
        while (tokens.next()) {
            if (tokens.is("from")) {
                String table = tokens.nextNameWithItsSchema();
                String alias = tokens.nextName();
                if (alias != null && alias.equalsIgnoreCase(tableOrAlias)) {
                    return table;
                }
            }
        }
        return tableOrAlias;
    }

    private static String tableOfADelete(SqlTokens tokens) {
        // Not always just after "delete": Hibernate sends "delete b1_0 from Book b1_0" on MySQL and SQL Server
        int depth = 0;
        while (tokens.next()) {
            if (tokens.is('(')) {
                depth++;
            } else if (tokens.is(')')) {
                depth--;
            } else if (depth == 0 && tokens.is("from")) {
                return tokens.nextNameWithItsSchema();
            }
        }
        return null;
    }

}
