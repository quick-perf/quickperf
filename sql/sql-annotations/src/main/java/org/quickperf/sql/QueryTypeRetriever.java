/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.QueryType;
import net.ttddyy.dsproxy.listener.QueryUtils;

public class QueryTypeRetriever {

    public static final QueryTypeRetriever INSTANCE = new QueryTypeRetriever();

    private QueryTypeRetriever() { }

    public QueryType typeOf(QueryInfo query) {
        String queryAsString = query.getQuery();
        String trimmedQuery = QueryUtils.removeCommentAndWhiteSpace(queryAsString);

        // Because of ttddyy bug
        if (       trimmedQuery.startsWith("DROP")
                || trimmedQuery.startsWith("drop")) {
            return QueryType.OTHER;
        }

        return QueryUtils.getQueryType(trimmedQuery);
    }
}
