/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.QueryType;
import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.sql.QueryTypeRetriever;
import org.quickperf.sql.SqlExecution;
import org.quickperf.sql.SqlExecutions;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SelectAnalysisExtractor implements ExtractablePerformanceMeasure<SqlExecutions, SelectAnalysis> {

    public static final SelectAnalysisExtractor INSTANCE = new SelectAnalysisExtractor();

    // The names of the other metadata tables start with one of these names: BATCH_JOB_EXECUTION_PARAMS for example
    private static final List<String> SPRING_BATCH_METADATA_TABLES = Arrays.asList(
            "BATCH_JOB_INSTANCE"
          , "BATCH_JOB_EXECUTION"
          , "BATCH_STEP_EXECUTION"
    );

    private SelectAnalysisExtractor() { }

    @Override
    public SelectAnalysis extractPerfMeasureFrom(SqlExecutions sqlExecutions) {

        int selectNumber = sqlExecutions.retrieveQueryNumberOfType(QueryType.SELECT);

        boolean sameSelectTypesWithDifferentParamValues = false;

        int sameSelectsNumber = 0;

        SqlSelects sqlSelects = new SqlSelects();
        for (SqlExecution sqlExecution : sqlExecutions) {
            for (QueryInfo query : sqlExecution.getQueries()) {
                if (isSelectType(query)) {
                    String queryAsString = query.getQuery();
                    List<Object> paramsList = QueryParamsExtractor.INSTANCE.getParamsOf(query);
                    ParamsCalls paramsCalls = sqlSelects.get(queryAsString);
                    if (paramsCalls == null) {
                        sqlSelects.addNew(queryAsString, paramsList);
                    } else if (paramsCalls.add(paramsList)) {
                        if (!sameSelectTypesWithDifferentParamValues
                         && !readsSpringBatchMetadata(query)) {
                            sameSelectTypesWithDifferentParamValues = true;
                        }
                    } else {
                        if (sameSelectsNumber == 0) {
                            sameSelectsNumber = 1;
                        }
                        sameSelectsNumber++;
                    }
                }
            }
        }

        return new SelectAnalysis(selectNumber
                                , sameSelectsNumber
                                , sameSelectTypesWithDifferentParamValues
        );

    }

    private boolean isSelectType(QueryInfo query) {
        QueryType queryType = QueryTypeRetriever.INSTANCE.typeOf(query);
        return QueryType.SELECT.equals(queryType);
    }

    // Spring Batch repeats these SELECTs with different parameter values for each step, partition or launch of a job:
    // they are not N+1 selects.
    private boolean readsSpringBatchMetadata(QueryInfo query) {
        String sql = query.getQuery();
        for (String table : SPRING_BATCH_METADATA_TABLES) {
            // An application table can have a BATCH_JOB_EXECUTION_ID column
            if (sql.contains(table) && !sql.contains(table + "_ID")) {
                return true;
            }
        }
        return false;
    }

    private static class SqlSelects {

        private final Map<String, ParamsCalls> callsParamsByQuery = new HashMap<String, ParamsCalls>();

        ParamsCalls get(String queryAsString) {
            return callsParamsByQuery.get(queryAsString);
        }

        void addNew(String queryAsString, List<Object> params) {
            ParamsCalls paramsCalls = new ParamsCalls();
            paramsCalls.add(params);
            callsParamsByQuery.put(queryAsString, paramsCalls);
        }

    }

    private static class ParamsCalls {

        private final Set<List<Object>> paramsCalls = new HashSet<List<Object>>();

        boolean add(List<Object> params) {
            return paramsCalls.add(params);
        }

    }

}
