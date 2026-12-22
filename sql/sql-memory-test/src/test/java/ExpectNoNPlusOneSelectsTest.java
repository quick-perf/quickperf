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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

@SuppressWarnings("deprecation")
public class ExpectNoNPlusOneSelectsTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class NPlusOneSelects extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    should_fail_if_n_plus_one_selects() {

        // GIVEN
        Class<?> testClass = NPlusOneSelects.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testResult = printableResult.toString();
        assertThat(testResult)
                .contains("Same SELECT types with different parameter values")
                .contains("This SELECT is executed with 2 different parameter values:")
                .contains("JDBC roundtrips")
                .contains("N+1")
                .contains("@ExpectNoNPlusOneSelects(threshold = 3)");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TwoSameSelects extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects
        public void execute_two_same_selects() {
            EntityManager em = emf.createEntityManager();

            String hqlQuery =   " FROM " + Book.class.getCanonicalName() + " b"
                              + " WHERE b.id=:idParam";

            Query query = em.createQuery(hqlQuery);
            query.setParameter("idParam", 2L);
            query.getResultList();

            Query query2 = em.createQuery(hqlQuery);
            query2.setParameter("idParam", 2L);
            query2.getResultList();

        }

    }

    @Test public void
    should_pass_with_two_same_selects() {

        // GIVEN
        Class<?> testClass = TwoSameSelects.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoNPlusOneSelects
    public static class NPlusOneSelectsAllowedOnMethod extends SqlTestBase {

        @Test
        @AllowNPlusOneSelects(comment = "N+1 selects are allowed here")
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    should_pass_if_n_plus_one_selects_are_allowed() {

        // GIVEN
        Class<?> testClass = NPlusOneSelectsAllowedOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @DisableSameSelectTypesWithDifferentParamValues
    public static class DeprecatedAnnotationOnClassAndNPlusOneSelectsAllowedOnMethod extends SqlTestBase {

        @Test
        @AllowNPlusOneSelects
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    allow_n_plus_one_selects_should_cancel_the_deprecated_disable_same_select_types_with_different_param_values() {

        // GIVEN
        Class<?> testClass = DeprecatedAnnotationOnClassAndNPlusOneSelectsAllowedOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoNPlusOneSelects
    public static class DeprecatedEnableAnnotationOnMethod extends SqlTestBase {

        @Test
        @EnableSameSelectTypesWithDifferentParamValues
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    the_deprecated_enable_same_select_types_with_different_param_values_should_cancel_expect_no_n_plus_one_selects() {

        // GIVEN
        Class<?> testClass = DeprecatedEnableAnnotationOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @DisableSameSelectTypesWithDifferentParamValues
    public static class DeprecatedAnnotationOnClassAndNewAnnotationOnMethod extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    should_report_n_plus_one_selects_once_if_the_deprecated_and_the_new_annotations_are_both_applied() {

        // GIVEN
        Class<?> testClass = DeprecatedAnnotationOnClassAndNewAnnotationOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        String testResult = printableResult.toString();
        assertThat(testResult)
                .containsOnlyOnce("Same SELECT types with different parameter values");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class WithAThresholdOf3 extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(threshold = 3)
        public void find_two_books() {
            findBooks(2);
        }

        @Test
        @ExpectNoNPlusOneSelects(threshold = 3)
        public void find_three_books() {
            findBooks(3);
        }

        private void findBooks(int number) {
            EntityManager em = emf.createEntityManager();
            for (long id = 1; id <= number; id++) {
                em.find(Book.class, id);
            }
        }

    }

    @Test public void
    should_fail_only_from_the_threshold() {

        // GIVEN
        Class<?> testClass = WithAThresholdOf3.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("find_three_books")
                .contains("This SELECT is executed with 3 different parameter values:")
                .doesNotContain("find_two_books");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoNPlusOneSelects
    public static class ThresholdOnMethod extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(threshold = 3)
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    the_threshold_of_the_method_should_replace_the_one_of_the_class() {

        // GIVEN
        Class<?> testClass = ThresholdOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @DisableSameSelectTypesWithDifferentParamValues
    public static class DeprecatedAnnotationOnClassAndThresholdOnMethod extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(threshold = 3)
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    the_threshold_should_be_applied_if_the_deprecated_annotation_is_also_applied() {

        // GIVEN
        Class<?> testClass = DeprecatedAnnotationOnClassAndThresholdOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoNPlusOneSelects(threshold = 3)
    public static class ThresholdOnClassAndDeprecatedAnnotationOnMethod extends SqlTestBase {

        @Test
        @DisableSameSelectTypesWithDifferentParamValues
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    the_deprecated_annotation_should_be_ignored_even_if_it_is_on_the_method() {

        // GIVEN
        Class<?> testClass = ThresholdOnClassAndDeprecatedAnnotationOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class WithAThresholdOf1 extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(threshold = 1)
        public void execute_one_select() {
            emf.createEntityManager().find(Book.class, 1L);
        }

    }

    @Test public void
    should_fail_if_the_threshold_is_lower_than_2() {

        // GIVEN
        Class<?> testClass = WithAThresholdOf1.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("[PERF] The threshold of @ExpectNoNPlusOneSelects has to be at least 2, but it is 1");

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class WithAnIgnoredTable extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(ignoredTables = "BOOK")
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    should_pass_if_the_table_is_ignored() {

        // GIVEN
        Class<?> testClass = WithAnIgnoredTable.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

    @RunWith(QuickPerfJUnitRunner.class)
    @ExpectNoNPlusOneSelects(ignoredTables = "BOOK")
    public static class IgnoredTableOnClassAndAnotherOneOnMethod extends SqlTestBase {

        @Test
        @ExpectNoNPlusOneSelects(ignoredTables = "SETTINGS")
        public void execute_two_same_select_types_with_two_diff_param_values() {
            executeTwoSameSelectTypesWithTwoDiffParamValues(emf.createEntityManager());
        }

    }

    @Test public void
    the_ignored_tables_of_the_method_should_replace_the_ones_of_the_class() {

        // GIVEN
        Class<?> testClass = IgnoredTableOnClassAndAnotherOneOnMethod.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("@ExpectNoNPlusOneSelects(threshold = 3, ignoredTables = {\"SETTINGS\"}) on the test method.");

    }

    private static void executeTwoSameSelectTypesWithTwoDiffParamValues(EntityManager em) {

        String paramName = "idParam";
        String hqlQuery = "FROM " + Book.class.getCanonicalName() + " b WHERE b.id=:" + paramName;

        Query query = em.createQuery(hqlQuery);
        query.setParameter(paramName, 2L);
        query.getResultList();

        Query query2 = em.createQuery(hqlQuery);
        query2.setParameter(paramName, 1L);
        query2.getResultList();

    }

}
