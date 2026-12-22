/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.formatter;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.logging.DefaultQueryLogEntryCreator;
import org.quickperf.sql.SqlFormatter;
import org.quickperf.sql.framework.ClassPath;

import java.util.List;

public class QuickPerfSqlFormatter {

    public static final QuickPerfSqlFormatter INSTANCE = new QuickPerfSqlFormatter();

    private static final QuickPerfQueryLogEntryCreator PRETTY_QUERY_LOG_ENTRY_CREATOR = new QuickPerfQueryLogEntryCreator();

    private static class QuickPerfQueryLogEntryCreator extends DefaultQueryLogEntryCreator {

        @Override
        protected String formatQuery(String query) {
            return QuickPerfSqlFormatter.SQL_FORMATTER.formatQuery(query);
        }

    }

    private QuickPerfSqlFormatter() { }

    public String format(ExecutionInfo executionInfo, List<QueryInfo> queries) {
        final boolean writeDataSourceName = false;
        final boolean writeConnectionId = false;
        final boolean writeIsolation = false;
        return PRETTY_QUERY_LOG_ENTRY_CREATOR.getLogEntry(executionInfo
                                                        , queries
                                                        , writeDataSourceName
                                                        , writeConnectionId
                                                        , writeIsolation);
    }

    public String formatQuery(String query) {
        return SQL_FORMATTER.formatQuery(query);
    }

    private static final SqlFormatter SQL_FORMATTER = buildSqlFormatter();

    private static SqlFormatter buildSqlFormatter() {

        SqlFormatter sqlFormatterDefinedByUser =
                SqlFormatterDefinedByUserRetriever.INSTANCE.retrieveSqlFormatterDefinedByUser();

        if (!sqlFormatterDefinedByUser.equals(SqlFormatter.NONE)) {
            return sqlFormatterDefinedByUser;
        }

        if (ClassPath.INSTANCE.containsHibernate()) {
            return SqlFormatterBasedOnHibernate.INSTANCE;
        }

        return SqlFormatter.NONE;

    }

}
