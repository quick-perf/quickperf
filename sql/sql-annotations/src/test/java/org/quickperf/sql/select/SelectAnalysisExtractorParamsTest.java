/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import org.junit.Test;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.sql.select.analysis.SelectAnalysisExtractor;

import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SelectAnalysisExtractorParamsTest {

    @Test
    public void should_extract_parameters_once_per_select_and_detect_different_params() throws Exception {
        String select = "SELECT * FROM Book WHERE id = ?";
        QueryInfo query1 = selectWithSingleParam(select, 1L);
        QueryInfo query2 = selectWithSingleParam(select, 2L);

        SelectAnalysis analysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(executionsOf(query1, query2));

        assertThat(analysis.getSameSelectTypesWithDifferentParamValues().evaluate()).isTrue();
        assertThat(analysis.hasSameSelects()).isFalse();
        verify(query1, times(1)).getParametersList();
        verify(query2, times(1)).getParametersList();
    }

    @Test
    public void should_detect_duplicate_params_including_null_and_count_matches() throws Exception {
        String select = "SELECT * FROM Book WHERE author = ?";
        QueryInfo query1 = selectWithSingleParam(select, null);
        QueryInfo query2 = selectWithSingleParam(select, null);
        QueryInfo query3 = selectWithSingleParam(select, null);

        SelectAnalysis analysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(
                executionsOf(query1, query2, query3));

        assertThat(analysis.getSameSelectTypesWithDifferentParamValues().evaluate()).isFalse();
        assertThat(analysis.hasSameSelects()).isTrue();
        assertThat(analysis.hasOnlySameSelects()).isTrue();
    }

    @Test
    public void should_handle_distinct_null_vs_non_null_params_as_different() throws Exception {
        String select = "SELECT * FROM Book WHERE author = ?";
        QueryInfo query1 = selectWithSingleParam(select, null);
        QueryInfo query2 = selectWithSingleParam(select, "Ada");

        SelectAnalysis analysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(
                executionsOf(query1, query2));

        assertThat(analysis.getSameSelectTypesWithDifferentParamValues().evaluate()).isTrue();
        assertThat(analysis.hasSameSelects()).isFalse();
    }

    @Test
    public void should_handle_empty_parameter_list_without_duplicates_or_n_plus_one() throws SQLException {
        String select = "SELECT * FROM Book";
        QueryInfo query1 = mock(QueryInfo.class);
        when(query1.getQuery()).thenReturn(select);
        when(query1.getParametersList()).thenReturn(Collections.<List<ParameterSetOperation>>emptyList());

        SelectAnalysis analysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(executionsOf(query1));

        assertThat(analysis.getSameSelectTypesWithDifferentParamValues().evaluate()).isFalse();
        assertThat(analysis.hasSameSelects()).isFalse();
        verify(query1, times(1)).getParametersList();
    }

    @Test
    public void should_handle_large_number_of_distinct_select_params_linearly() throws Exception {
        String select = "SELECT * FROM Book WHERE id = ?";
        int count = 5000;
        List<QueryInfo> queries = new ArrayList<QueryInfo>(count);
        for (int i = 0; i < count; i++) {
            queries.add(selectWithSingleParam(select, i));
        }

        SelectAnalysis analysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(
                executionsOf(queries.toArray(new QueryInfo[count])));

        assertThat(analysis.getSameSelectTypesWithDifferentParamValues().evaluate()).isTrue();
        assertThat(analysis.hasSameSelects()).isFalse();
    }

    private static QueryInfo selectWithSingleParam(String sql, Object paramValue) throws Exception {
        QueryInfo queryInfo = mock(QueryInfo.class);
        when(queryInfo.getQuery()).thenReturn(sql);
        Method method = ParameterSetOperation.class.getMethod("getArgs");
        ParameterSetOperation op = new ParameterSetOperation(method, new Object[]{1, paramValue});
        List<List<ParameterSetOperation>> paramsList = Collections.singletonList(Collections.singletonList(op));
        when(queryInfo.getParametersList()).thenReturn(paramsList);
        return queryInfo;
    }

    private static SqlExecutions executionsOf(QueryInfo... queries) throws SQLException {
        ExecutionInfo execInfo = mock(ExecutionInfo.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(execInfo.getResult()).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(mock(ResultSetMetaData.class));

        SqlExecutions sqlExecutions = new SqlExecutions();
        sqlExecutions.add(execInfo, Arrays.asList(queries));
        return sqlExecutions;
    }

}
