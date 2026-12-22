/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import org.junit.Test;
import org.quickperf.issue.PerfIssue;
import org.quickperf.sql.SqlExecutions;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.quickperf.sql.select.analysis.SelectAnalysis;
import org.quickperf.sql.select.analysis.SelectAnalysisExtractor;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.singletonList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.sql.annotation.SqlAnnotationBuilder.expectNoNPlusOneSelects;

public class NPlusOneSelectsTest {

    private static final QueryInfo PLAYERS = new QueryInfo("SELECT * FROM Player");

    private static final QueryInfo COUNTRIES = new QueryInfo("SELECT * FROM Country");

    @Test public void
    should_detect_the_same_select_with_two_different_param_values_by_default() {
        assertThat(isReported(expectNoNPlusOneSelects(), PLAYERS, team(1), team(2))).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(), team(1), team(2))).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(), PLAYERS, team(1), team(2), team(3))).isTrue();
    }

    @Test public void
    should_detect_the_same_select_from_the_threshold() {

        ExpectNoNPlusOneSelects thresholdOf3 = expectNoNPlusOneSelects(3);
        assertThat(isReported(thresholdOf3, PLAYERS, team(1), team(2))).isFalse();
        assertThat(isReported(thresholdOf3, PLAYERS, team(1), team(2), team(3))).isTrue();
        assertThat(isReported(thresholdOf3, PLAYERS, team(1), team(2), team(3), team(4))).isTrue();

        ExpectNoNPlusOneSelects thresholdOf4 = expectNoNPlusOneSelects(4);
        assertThat(isReported(thresholdOf4, PLAYERS, team(1), team(2), team(3))).isFalse();
        assertThat(isReported(thresholdOf4, PLAYERS, team(1), team(2), team(3), team(4))).isTrue();

    }

    @Test public void
    should_not_depend_on_the_order_of_the_statements() {
        assertThat(isReported(expectNoNPlusOneSelects(), team(1), COUNTRIES, address(3), team(2), PLAYERS)).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(3), team(1), COUNTRIES, team(2), address(3), team(3))).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(3), PLAYERS, team(1), COUNTRIES, address(3), team(2))).isFalse();
    }

    @Test public void
    should_count_a_param_value_once() {
        assertThat(isReported(expectNoNPlusOneSelects(), PLAYERS, team(1), team(1), team(1))).isFalse();
        // Ten players of two teams, without persistence context for example
        assertThat(isReported(expectNoNPlusOneSelects(3), PLAYERS, team(1), team(2), team(1), team(2), team(1))).isFalse();
    }

    @Test public void
    should_count_the_param_values_of_each_select_separately() {
        assertThat(isReported(expectNoNPlusOneSelects(), PLAYERS, COUNTRIES, team(1), address(2))).isFalse();
        assertThat(isReported(expectNoNPlusOneSelects(3), team(1), address(1), team(2), address(2))).isFalse();
        assertThat(isReported(expectNoNPlusOneSelects(3), team(1), address(1), team(2), address(2), address(3))).isTrue();
    }

    @Test public void
    should_ignore_the_selects_without_param() {
        assertThat(isReported(expectNoNPlusOneSelects(), PLAYERS, PLAYERS, PLAYERS)).isFalse();
    }

    @Test public void
    should_ignore_the_statements_that_are_not_selects() {
        QueryInfo update1 = withParam("UPDATE Team SET name = 'name' WHERE id = ?", 1);
        QueryInfo update2 = withParam("UPDATE Team SET name = 'name' WHERE id = ?", 2);
        assertThat(isReported(expectNoNPlusOneSelects(), update1, update2)).isFalse();
        assertThat(isReported(expectNoNPlusOneSelects(), team(1), update1, team(2), update2)).isTrue();
    }

    @Test public void
    should_not_detect_n_plus_one_selects_without_select() {
        assertThat(isReported(expectNoNPlusOneSelects())).isFalse();
    }

    @Test public void
    should_compare_the_content_of_the_params_that_are_arrays() {
        assertThat(isReported(expectNoNPlusOneSelects(), team(new byte[]{1}), team(new byte[]{1}))).isFalse();
        assertThat(isReported(expectNoNPlusOneSelects(), team(new byte[]{1}), team(new byte[]{2}))).isTrue();
    }

    @Test public void
    should_describe_the_select_with_the_most_different_param_values() {

        // WHEN
        PerfIssue perfIssue = verify(expectNoNPlusOneSelects()
                                   , address(1), address(2), team(1), team(2), team(3), team(1), address(1));

        // THEN
        assertThat(perfIssue.getDescription())
                .startsWith("Same SELECT types with different parameter values")
                .containsOnlyOnce("This SELECT is executed with 3 different parameter values:")
                .contains("SELECT * FROM Team WHERE id = ?")
                .doesNotContain("Address")
                .contains("JDBC roundtrips")
                .contains("you can use @ExpectNoNPlusOneSelects(threshold = 4) on the test method.")
                .contains("only if a SELECT of the test is executed with at least 4 different parameter values.")
                .contains("for example, 4 players of 4 different teams, not 4 players of the same team.");

    }

    @Test public void
    the_proposed_threshold_should_accept_the_selects() {
        QueryInfo[] queries = {address(1), address(2), team(1), team(2), team(3)};
        assertThat(isReported(expectNoNPlusOneSelects(3), queries)).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(4), queries)).isFalse();
    }

    @Test public void
    should_reject_a_threshold_lower_than_2() {

        for (int threshold : new int[]{1, 0, -1}) {

            // WHEN
            PerfIssue perfIssue = verify(expectNoNPlusOneSelects(threshold));

            // THEN
            assertThat(perfIssue.getDescription())
                    .isEqualTo("The threshold of @ExpectNoNPlusOneSelects has to be at least 2, but it is " + threshold);

        }

    }

    @Test public void
    should_ignore_the_selects_of_the_ignored_tables() {
        ExpectNoNPlusOneSelects ignoringTeam = expectNoNPlusOneSelects(2, "team");
        assertThat(isReported(ignoringTeam, team(1), team(2), team(3))).isFalse();
        assertThat(isReported(ignoringTeam, team(1), team(2), address(1))).isFalse();
        assertThat(isReported(ignoringTeam, team(1), team(2), team(3), address(1), address(2))).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(2, "TEAM", "ADDRESS"), team(1), team(2), address(1), address(2))).isFalse();
        assertThat(isReported(expectNoNPlusOneSelects(2, "TEA", "EAM", "", "id"), team(1), team(2))).isTrue();
    }

    @Test public void
    should_not_ignore_a_select_that_also_reads_another_table() {
        QueryInfo player1 = withParam("SELECT * FROM Player p JOIN Team t ON t.id = p.team_id WHERE p.id = ?", 1);
        QueryInfo player2 = withParam("SELECT * FROM Player p JOIN Team t ON t.id = p.team_id WHERE p.id = ?", 2);
        assertThat(isReported(expectNoNPlusOneSelects(2, "TEAM"), player1, player2)).isTrue();
        assertThat(isReported(expectNoNPlusOneSelects(2, "TEAM", "PLAYER"), player1, player2)).isFalse();
    }

    @Test public void
    should_describe_a_select_that_is_not_ignored_and_keep_the_ignored_tables_in_the_proposed_annotation() {

        // WHEN
        PerfIssue perfIssue = verify(expectNoNPlusOneSelects(2, "TEAM", "DOMAIN\\user.SETTINGS")
                                   , team(1), team(2), team(3), address(1), address(2));

        // THEN
        assertThat(perfIssue.getDescription())
                .contains("This SELECT is executed with 2 different parameter values:")
                .contains("SELECT * FROM Address WHERE id = ?")
                .doesNotContain("SELECT * FROM Team")
                .contains("you can use @ExpectNoNPlusOneSelects(threshold = 3, ignoredTables = {\"TEAM\", \"DOMAIN\\\\user.SETTINGS\"})"
                        + " on the test method.");

    }

    // @AnalyzeSql, the deprecated annotation and the suggestions of other annotations have no threshold
    @Test public void
    should_find_same_select_types_from_two_different_param_values_without_threshold() {
        assertThat(analyze(team(1), team(1)).getSameSelectTypesWithDifferentParamValues().evaluate()).isFalse();
        assertThat(analyze(team(1), team(2)).getSameSelectTypesWithDifferentParamValues().evaluate()).isTrue();
    }

    private static boolean isReported(ExpectNoNPlusOneSelects annotation, QueryInfo... queries) {
        return !PerfIssue.NONE.equals(verify(annotation, queries));
    }

    private static PerfIssue verify(ExpectNoNPlusOneSelects annotation, QueryInfo... queries) {
        return HasNPlusOneSelectsVerifier.INSTANCE.verifyPerfIssue(annotation, analyze(queries));
    }

    private static SelectAnalysis analyze(QueryInfo... queries) {
        SqlExecutions sqlExecutions = new SqlExecutions();
        for (QueryInfo query : queries) {
            sqlExecutions.add(new ExecutionInfo(), singletonList(query));
        }
        return SelectAnalysisExtractor.INSTANCE.extractPerfMeasureFrom(sqlExecutions);
    }

    private static QueryInfo team(Object id) {
        return withParam("SELECT * FROM Team WHERE id = ?", id);
    }

    private static QueryInfo address(Object id) {
        return withParam("SELECT * FROM Address WHERE id = ?", id);
    }

    private static QueryInfo withParam(String sql, Object value) {
        ParameterSetOperation parameter = new ParameterSetOperation(
                PreparedStatement.class.getMethods()[0], new Object[]{1, value});
        List<ParameterSetOperation> parameters = new ArrayList<>(singletonList(parameter));
        QueryInfo query = new QueryInfo(sql);
        query.getParametersList().add(parameters);
        return query;
    }

}
