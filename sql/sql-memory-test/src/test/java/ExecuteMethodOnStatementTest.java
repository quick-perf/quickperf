/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.annotation.ExpectSelect;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class ExecuteMethodOnStatementTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class ExecuteOnStatement extends SqlTestBase {

        @Test
        @ExpectSelect
        public void call_execute_method_on_statement() throws SQLException {
            try(Connection connection = getConnection();
                Statement statement = connection.createStatement()) {
                statement.execute("select isbn from Book");
            }
        }

    }

    @Test public void
    should_not_fail_with_execute_method_on_statement() {

        // GIVEN
        Class<?> testClass = ExecuteOnStatement.class;

        // WHEN
        PrintableResult testResult = testResult(testClass);

        // THEN
        assertThat(testResult.failureCount()).isZero();

    }


}
