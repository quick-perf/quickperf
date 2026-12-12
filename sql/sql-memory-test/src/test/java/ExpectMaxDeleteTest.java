/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.Book;
import org.quickperf.sql.annotation.ExpectMaxDelete;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class ExpectMaxDeleteTest {

	@RunWith(QuickPerfJUnitRunner.class)
    public static class AClassHavingAMethodAnnotatedWithExpectMaxDelete extends SqlTestBase {

        @Test
        @ExpectMaxDelete(0)
        public void execute_one_delete_but_no_delete_expected() {
            EntityManager em = emf.createEntityManager();
            em.getTransaction().begin();

            Query query = em.createQuery("DELETE FROM " + Book.class.getCanonicalName());
            query.executeUpdate();

            em.getTransaction().commit();
        }

    }

    @Test public void
    should_fail_if_the_number_of_sql_statements_is_greater_than_the_number_expected_with_annotation_on_method() {

        // GIVEN
        Class<?> testClass = AClassHavingAMethodAnnotatedWithExpectMaxDelete.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("You may think that at most <0> delete statement was sent to the database")
                .contains("But there is in fact <1>...");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class AClassHavingAMethodAnnotatedWithExpectMaxDeleteAndHavingNoPerfIssue extends SqlTestBase {

        @ExpectMaxDelete(1)
        @Test
        public void execute_one_delete() {
            EntityManager em = emf.createEntityManager();
            em.getTransaction().begin();

            Query query = em.createQuery("DELETE FROM " + Book.class.getCanonicalName());
            query.executeUpdate();

            em.getTransaction().commit();
        }

    }

    @Test public void
    should_not_fail_if_the_performance_property_is_respected() {

        // GIVEN
        Class<?> testClass = AClassHavingAMethodAnnotatedWithExpectMaxDeleteAndHavingNoPerfIssue.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }
    
}
