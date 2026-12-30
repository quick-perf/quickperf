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
import org.quickperf.sql.select.analysis.SelectAnalysis.SameSelectTypesWithDifferentParamValues;
import org.quickperf.sql.select.analysis.SelectAnalysisExtractor;
import org.quickperf.unit.Count;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SpringBatchMetadataSelectsTest {

    private static final String LAST_STEP_EXECUTION =
              "SELECT SE.STEP_EXECUTION_ID, SE.STEP_NAME, JE.JOB_EXECUTION_ID\n"
            + "FROM BATCH_JOB_EXECUTION JE\n"
            + "\tJOIN BATCH_STEP_EXECUTION SE ON SE.JOB_EXECUTION_ID = JE.JOB_EXECUTION_ID\n"
            + "WHERE JE.JOB_INSTANCE_ID = 1 AND SE.STEP_NAME = ?\n"
            + "ORDER BY SE.CREATE_TIME DESC, SE.STEP_EXECUTION_ID DESC\n";

    @Test public void
    should_not_detect_an_n_plus_one_select_if_spring_batch_metadata_is_read() throws SQLException {

        String[] metadataSelects = {
                LAST_STEP_EXECUTION
              , "SELECT JOB_INSTANCE_ID, JOB_NAME FROM BATCH_JOB_INSTANCE WHERE JOB_NAME = ?"
              , "SELECT VERSION FROM BATCH_JOB_EXECUTION WHERE JOB_EXECUTION_ID=?"
              , "SELECT PARAMETER_NAME FROM BATCH_JOB_EXECUTION_PARAMS WHERE JOB_EXECUTION_ID = ?"
              , "SELECT SHORT_CONTEXT FROM BATCH_JOB_EXECUTION_CONTEXT WHERE JOB_EXECUTION_ID = ?"
              , "SELECT VERSION FROM BATCH_STEP_EXECUTION WHERE STEP_EXECUTION_ID = ?"
              , "SELECT SHORT_CONTEXT FROM BATCH_STEP_EXECUTION_CONTEXT WHERE STEP_EXECUTION_ID = ?"
              , "SELECT ID FROM BATCH_JOB_SEQ WHERE UNIQUE_KEY = ?"
              , "SELECT ID FROM BATCH_JOB_INSTANCE_SEQ WHERE UNIQUE_KEY = ?"
              , "SELECT ID FROM BATCH_JOB_EXECUTION_SEQ WHERE UNIQUE_KEY = ?"
              , "SELECT ID FROM BATCH_STEP_EXECUTION_SEQ WHERE UNIQUE_KEY = ?"
              , "SELECT JOB_NAME FROM my_schema.BATCH_JOB_INSTANCE WHERE JOB_NAME = ?"
              , "SELECT JOB_NAME FROM MY_APP_BATCH_JOB_INSTANCE WHERE JOB_NAME = ?"
              , "select job_name from batch_job_instance where job_name = ?"
        };

        for (String select : metadataSelects) {
            assertThat(hasNPlusOneSelect(select)).as(select).isFalse();
        }

    }

    @Test public void
    should_detect_an_n_plus_one_select_if_an_application_table_is_read() throws SQLException {

        String[] otherSelects = {
                "SELECT TITLE FROM BOOK WHERE ID = ?"
              , "SELECT TITLE FROM BOOK WHERE BATCH_JOB_EXECUTION_ID = ?"
              , "SELECT STATUS FROM BATCH_JOB_REQUEST WHERE ID = ?"
              , "SELECT TITLE FROM BOOK B JOIN BATCH_JOB_EXECUTION JE ON JE.JOB_EXECUTION_ID = B.JOB_ID WHERE B.ID = ?"
        };

        for (String select : otherSelects) {
            assertThat(hasNPlusOneSelect(select)).as(select).isTrue();
        }

    }

    @Test public void
    should_ignore_the_spring_batch_metadata_even_if_other_tables_are_ignored() throws SQLException {

        // GIVEN
        String settingsOfAJob = "SELECT VALUE FROM SETTINGS S"
                              + " JOIN BATCH_JOB_INSTANCE JI ON JI.JOB_NAME = S.JOB_NAME WHERE JI.JOB_INSTANCE_ID = ?";
        SqlExecutions sqlExecutions = new SqlExecutions();
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 1");
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 2");
        addExecution(sqlExecutions, settingsOfAJob, "id 1");
        addExecution(sqlExecutions, settingsOfAJob, "id 2");

        // WHEN
        SelectAnalysis selectAnalysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions);

        // THEN
        assertThat(selectAnalysis.getSameSelectTypesWithDifferentParamValuesIgnoring("SETTINGS").evaluate()).isFalse();
        assertThat(selectAnalysis.getSameSelectTypesWithDifferentParamValuesIgnoring("BOOK").getSelect())
                .isEqualTo(settingsOfAJob);

    }

    @Test public void
    should_not_count_the_spring_batch_metadata_with_the_selects_of_an_application_table() throws SQLException {

        // GIVEN
        SqlExecutions sqlExecutions = new SqlExecutions();
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 1");
        addExecution(sqlExecutions, "SELECT TITLE FROM BOOK WHERE ID = ?", "id 1");
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 2");
        addExecution(sqlExecutions, "SELECT TITLE FROM BOOK WHERE ID = ?", "id 2");
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 3");

        // WHEN
        SelectAnalysis selectAnalysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions);

        // THEN
        SameSelectTypesWithDifferentParamValues sameSelectTypesWithDifferentParamValues =
                selectAnalysis.getSameSelectTypesWithDifferentParamValues();
        assertThat(sameSelectTypesWithDifferentParamValues.getSelect()).isEqualTo("SELECT TITLE FROM BOOK WHERE ID = ?");
        assertThat(sameSelectTypesWithDifferentParamValues.getParamValuesNumber()).isEqualTo(2);

    }

    @Test public void
    should_count_the_selects_of_the_spring_batch_metadata() throws SQLException {

        // GIVEN
        SqlExecutions sqlExecutions = new SqlExecutions();
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 1");
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 2");
        addExecution(sqlExecutions, LAST_STEP_EXECUTION, "step 2");

        // WHEN
        SelectAnalysis selectAnalysis = SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions);

        // THEN
        assertThat(selectAnalysis.getSelectNumber().isEqualTo(new Count(3))).isTrue();
        assertThat(selectAnalysis.hasSameSelects()).isTrue();

    }

    private static boolean hasNPlusOneSelect(String select) throws SQLException {
        SqlExecutions sqlExecutions = new SqlExecutions();
        addExecution(sqlExecutions, select, "value 1");
        addExecution(sqlExecutions, select, "value 2");
        return SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions)
              .getSameSelectTypesWithDifferentParamValues()
              .evaluate();
    }

    private static void addExecution(SqlExecutions sqlExecutions, String select, String paramValue) throws SQLException {

        ResultSet resultSet = mock(ResultSet.class);
        when(resultSet.getMetaData()).thenReturn(mock(ResultSetMetaData.class));

        ExecutionInfo executionInfo = new ExecutionInfo();
        executionInfo.setResult(resultSet);

        ParameterSetOperation parameter = new ParameterSetOperation(
                PreparedStatement.class.getMethods()[0], new Object[]{1, paramValue});

        QueryInfo queryInfo = new QueryInfo(select);
        queryInfo.getParametersList().add(singletonList(parameter));

        sqlExecutions.add(executionInfo, singletonList(queryInfo));

    }

}
