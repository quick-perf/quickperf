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
import org.quickperf.sql.select.analysis.SelectAnalysis.SameSelectTypesWithDifferentParamValues;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SelectAnalysisExtractor implements ExtractablePerformanceMeasure<SqlExecutions, SelectAnalysis> {

    public static final SelectAnalysisExtractor INSTANCE = new SelectAnalysisExtractor();

    private SelectAnalysisExtractor() { }

    @Override
    public SelectAnalysis extractPerfMeasureFrom(SqlExecutions sqlExecutions) {

        int selectNumber = sqlExecutions.retrieveQueryNumberOfType(QueryType.SELECT);

        int sameSelectsNumber = 0;

        SqlSelects sqlSelects = new SqlSelects();
        for (SqlExecution sqlExecution : sqlExecutions) {
            for (QueryInfo query : sqlExecution.getQueries()) {
                if (isSelectType(query) && !sqlSelects.add(query)) {
                    if(sameSelectsNumber == 0) {
                        sameSelectsNumber = 1;
                    }
                    sameSelectsNumber++;
                }
            }
        }

        return new SelectAnalysis(selectNumber
                                , sameSelectsNumber
                                , sqlSelects.getSelectsWithDifferentParamValues()
        );

    }

    private boolean isSelectType(QueryInfo query) {
        QueryType queryType = QueryTypeRetriever.INSTANCE.typeOf(query);
        return QueryType.SELECT.equals(queryType);
    }

    private static class SqlSelects {

        private final Map<String, Set<ParamValues>> paramValuesBySelect = new LinkedHashMap<>();

        // Returns false if the same SELECT was already executed with the same parameter values
        boolean add(QueryInfo query) {
            Set<ParamValues> paramValues = paramValuesBySelect.get(query.getQuery());
            if (paramValues == null) {
                paramValues = new HashSet<>();
                paramValuesBySelect.put(query.getQuery(), paramValues);
            }
            return paramValues.add(new ParamValues(QueryParamsExtractor.INSTANCE.getParamsOf(query)));
        }

        List<SameSelectTypesWithDifferentParamValues> getSelectsWithDifferentParamValues() {
            List<SameSelectTypesWithDifferentParamValues> selects = new ArrayList<>();
            for (Map.Entry<String, Set<ParamValues>> select : paramValuesBySelect.entrySet()) {
                int paramValuesNumber = select.getValue().size();
                if (paramValuesNumber > 1) {
                    selects.add(new SameSelectTypesWithDifferentParamValues(select.getKey(), paramValuesNumber));
                }
            }
            return selects;
        }

    }

}
