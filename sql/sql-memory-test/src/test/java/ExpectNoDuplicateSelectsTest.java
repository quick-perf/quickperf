/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.Book;
// On-demand import: with source 8, javac warns on the single-type import of a deprecated annotation, even with
// @SuppressWarnings("deprecation")
import org.quickperf.sql.annotation.*;

import javax.persistence.EntityManager;
import javax.persistence.Query;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

@SuppressWarnings("deprecation")
public class ExpectNoDuplicateSelectsTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class DuplicateSelects extends SqlTestBase {

        @Test
        @ExpectNoDuplicateSelects
        public void execute_two_same_selects_with_same_params() {
            executeTwoSameSelectsWithSameParams(emf.createEntityManager());
        }

    }

    @Test public void
    should_fail_if_duplicate_selects() {

        // GIVEN
        Class<?> testClass = DuplicateSelects.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("[PERF] Same SELECT statements");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class SameSelectTypesWithDifferentParamValues extends SqlTestBase {

        @Test
        @ExpectNoDuplicateSelects
        public void execute_two_same_select_types_with_different_param_values() {
            EntityManager em = emf.createEntityManager();

            String hqlQuery = "FROM " + Book.class.getCanonicalName() + " b WHERE b.id = :idParam";

            Query query1 = em.createQuery(hqlQuery);
            query1.setParameter("idParam", 3L);
            query1.getResultList();

            Query query2 = em.createQuery(hqlQuery);
            query2.setParameter("idParam", 1L);
            query2.getResultList();

        }

    }

    @Test public void
    should_pass_with_same_select_types_with_different_param_values() {

        // GIVEN
        Class<?> testClass = SameSelectTypesWithDifferentParamValues.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoDuplicateSelects
    public static class DuplicateSelectsAllowedOnMethod extends SqlTestBase {

        @Test
        @AllowDuplicateSelects(comment = "Duplicate selects are allowed here")
        public void execute_two_same_selects_with_same_params() {
            executeTwoSameSelectsWithSameParams(emf.createEntityManager());
        }

    }

    @Test public void
    should_pass_if_duplicate_selects_are_allowed() {

        // GIVEN
        Class<?> testClass = DuplicateSelectsAllowedOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @DisableSameSelects
    public static class DeprecatedAnnotationOnClassAndDuplicateSelectsAllowedOnMethod extends SqlTestBase {

        @Test
        @AllowDuplicateSelects
        public void execute_two_same_selects_with_same_params() {
            executeTwoSameSelectsWithSameParams(emf.createEntityManager());
        }

    }

    @Test public void
    allow_duplicate_selects_should_cancel_the_deprecated_disable_same_selects() {

        // GIVEN
        Class<?> testClass = DeprecatedAnnotationOnClassAndDuplicateSelectsAllowedOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoDuplicateSelects
    public static class DeprecatedEnableAnnotationOnMethod extends SqlTestBase {

        @Test
        @EnableSameSelects
        public void execute_two_same_selects_with_same_params() {
            executeTwoSameSelectsWithSameParams(emf.createEntityManager());
        }

    }

    @Test public void
    the_deprecated_enable_same_selects_should_cancel_expect_no_duplicate_selects() {

        // GIVEN
        Class<?> testClass = DeprecatedEnableAnnotationOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @DisableSameSelects
    public static class DeprecatedAnnotationOnClassAndNewAnnotationOnMethod extends SqlTestBase {

        @Test
        @ExpectNoDuplicateSelects
        public void execute_two_same_selects_with_same_params() {
            executeTwoSameSelectsWithSameParams(emf.createEntityManager());
        }

    }

    @Test public void
    should_report_duplicate_selects_once_if_the_deprecated_and_the_new_annotations_are_both_applied() {

        // GIVEN
        Class<?> testClass = DeprecatedAnnotationOnClassAndNewAnnotationOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .containsOnlyOnce("[PERF] Same SELECT statements");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class DuplicateSelectsWithABinaryParam extends SqlTestBase {

        @Test
        @ExpectNoDuplicateSelects
        public void execute_two_same_selects_with_same_binary_param() throws SQLException {
            try (PreparedStatement statement = getConnection().prepareStatement("SELECT title FROM Book WHERE title = RAWTOHEX(?)")) {
                for (int i = 1; i <= 2; i++) {
                    statement.setBytes(1, new byte[]{0, 1});
                    statement.executeQuery().close();
                }
            }
        }

    }

    @Test public void
    should_fail_if_duplicate_selects_with_a_binary_param() {

        // GIVEN
        Class<?> testClass = DuplicateSelectsWithABinaryParam.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("[PERF] Same SELECT statements");

    }

    private static void executeTwoSameSelectsWithSameParams(EntityManager em) {

        String hqlQuery = "FROM " + Book.class.getCanonicalName() + " b WHERE b.id = :idParam";

        Query query1 = em.createQuery(hqlQuery);
        query1.setParameter("idParam", 3L);
        query1.getResultList();

        Query query2 = em.createQuery(hqlQuery);
        query2.setParameter("idParam", 3L);
        query2.getResultList();

    }

}
