/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class QueryParamsExtractor {

    static final QueryParamsExtractor INSTANCE = new QueryParamsExtractor();

    private QueryParamsExtractor() {}

    List<Object> getParamsOf(QueryInfo query) {

        List<ParameterSetOperation> parameterSetOperations = retrieveParameterSetOperations(query);
        if (parameterSetOperations.isEmpty()) {
            return Collections.emptyList();
        }

        List<Object> paramsList = new ArrayList<Object>(parameterSetOperations.size());
        for (ParameterSetOperation parameterSetOperation : parameterSetOperations) {
            Object[] paramsOfThisQuery = parameterSetOperation.getArgs();
            paramsList.add(paramsOfThisQuery[1]);
        }

        return paramsList;

    }

    private List<ParameterSetOperation> retrieveParameterSetOperations(QueryInfo query) {

        List<List<ParameterSetOperation>> allParametersLists = query.getParametersList();

        if(allParametersLists.isEmpty()) {
            return Collections.emptyList();
        }

        if(allParametersLists.size() > 1) {
            String message = "Several parameter set not managed, please create an issue"
                           + " on https://github.com/quick-perf/quickperf/issues describing your"
                           + " use case.";
            throw new IllegalStateException(message);
        }

        return allParametersLists.get(0);

    }

}
