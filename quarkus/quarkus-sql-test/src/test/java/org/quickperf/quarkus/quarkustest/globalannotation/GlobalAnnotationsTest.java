/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.globalannotation;

import io.agroal.api.AgroalDataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableGlobalAnnotations;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectMaxDelete;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// org.quickperf.QuickPerfConfiguration applies @ExpectMaxDelete(0) to each test
@DisableQuickPerf
public class GlobalAnnotationsTest {

    @QuarkusTest
    public static class ADeleteStatement {

        @Inject
        AgroalDataSource dataSource;

        @Test
        public void execute_a_delete_statement() throws SQLException {
            executeADeleteStatement();
        }

        @DisableGlobalAnnotations
        @Test
        public void execute_a_delete_statement_with_global_annotations_disabled() throws SQLException {
            executeADeleteStatement();
        }

        @ExpectMaxDelete(1)
        @Test
        public void execute_a_delete_statement_with_an_annotation_replacing_the_global_one() throws SQLException {
            executeADeleteStatement();
        }

        private void executeADeleteStatement() throws SQLException {
            try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
                statement.executeUpdate("delete from player where id = -1");
            }
        }

    }

    @Test
    public void should_apply_the_global_annotations_to_a_test_without_annotation() {
        ScenarioResult result = QuarkusScenarios.run(ADeleteStatement.class);
        assertThat(result.getFailureOf("execute_a_delete_statement"))
                .contains("[PERF] You may think that at most <0> delete statement was sent to the database");
    }

    @Test
    public void should_not_apply_the_global_annotations_to_a_test_disabling_them() {
        ScenarioResult result = QuarkusScenarios.run(ADeleteStatement.class);
        assertThat(result.isSuccessful("execute_a_delete_statement_with_global_annotations_disabled"))
                .as(result.toString()).isTrue();
    }

    @Test
    public void should_let_an_annotation_of_the_test_method_replace_the_global_annotation_of_the_same_type() {
        ScenarioResult result = QuarkusScenarios.run(ADeleteStatement.class);
        assertThat(result.isSuccessful("execute_a_delete_statement_with_an_annotation_replacing_the_global_one"))
                .as(result.toString()).isTrue();
    }

}
