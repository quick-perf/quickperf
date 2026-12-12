/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.Book;
import org.quickperf.sql.annotation.ExpectMaxJdbcQueryExecution;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class ExpectMaxJdbcQueryExecutionTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TwoJdbcQueryExecutionsButOneExpected extends SqlTestBase {

        @ExpectMaxJdbcQueryExecution(1)
        @Test
        public void execute_two_selects() {
            EntityManager em = emf.createEntityManager();
            Query query = em.createQuery("FROM " + Book.class.getCanonicalName());
            query.getResultList();
            query.getResultList();
        }

    }

    @Test public void
    should_fail_if_number_of_jdbc_query_executions_is_greater_than_expected() {

        // GIVEN
        Class<?> testClass = TwoJdbcQueryExecutionsButOneExpected.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testResult = printableResult.toString();
        assertThat(testResult).contains("You may think that there was at most <1> JDBC query execution")
                              .contains("But there are <2>...");


    }

}
