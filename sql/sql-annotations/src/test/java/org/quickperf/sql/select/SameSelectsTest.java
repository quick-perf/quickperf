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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.List;

import static java.util.Arrays.asList;
import static java.util.Collections.emptyList;
import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SameSelectsTest {

    //Not a use case with requests executed on a database waiting for to have a clear use case
    @Test public void
    should_return_true_with_exactly_same_selects_without_params() throws SQLException {

        // GIVEN
        String select = "SELECT * FROM Book";

        QueryInfo queryInfo1 = mock(QueryInfo.class);
        when(queryInfo1.getQuery()).thenReturn(select);
        List<List<ParameterSetOperation>> noParameterList = emptyList();
        when(queryInfo1.getParametersList()).thenReturn(noParameterList);

        QueryInfo queryInfo2 = mock(QueryInfo.class);
        when(queryInfo2.getQuery()).thenReturn(select);
        when(queryInfo2.getParametersList()).thenReturn(noParameterList);

        ExecutionInfo execInfo = mock(ExecutionInfo.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(execInfo.getResult()).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(mock(ResultSetMetaData.class));

        SqlExecutions sqlExecutions = new SqlExecutions();
        sqlExecutions.add(execInfo
                        , asList(queryInfo1, queryInfo2));

        // WHEN
        SelectAnalysisExtractor selectAnalysisExtractor = SelectAnalysisExtractor.INSTANCE;
        SelectAnalysis selectAnalysis = selectAnalysisExtractor.extractPerfMeasureFrom(sqlExecutions);

        // THEN
        assertThat(selectAnalysis.hasSameSelects()).isTrue();

    }

    @Test public void
    should_compare_the_content_of_the_params_that_are_arrays() {
        assertThat(hasSameSelects(new byte[]{1}, new byte[]{1})).isTrue();
        assertThat(hasSameSelects(new byte[]{1}, new byte[]{2})).isFalse();
    }

    private static boolean hasSameSelects(byte[] id1, byte[] id2) {
        SqlExecutions sqlExecutions = new SqlExecutions();
        sqlExecutions.add(new ExecutionInfo(), asList(selectById(id1), selectById(id2)));
        return SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions).hasSameSelects();
    }

    private static QueryInfo selectById(byte[] id) {
        ParameterSetOperation parameter = new ParameterSetOperation(
                PreparedStatement.class.getMethods()[0], new Object[]{1, id});
        QueryInfo query = new QueryInfo("SELECT * FROM Badge WHERE id = ?");
        query.getParametersList().add(singletonList(parameter));
        return query;
    }

}
