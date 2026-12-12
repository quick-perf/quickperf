/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;

public class GlobalAnnotationJUnit4Test {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TestClass extends SqlTestBaseJUnit4 {

        @Test
        public void execute_one_statement_containing_a_like_with_a_leading_wildcard() {
            EntityManager em = emf.createEntityManager();
            Query nativeQuery = em.createNativeQuery("SELECT * FROM Book b WHERE b.title LIKE  '%Ja'");
            nativeQuery.getResultList();
        }

    }

    @Test public void
    should_apply_global_annotation() {

        // GIVEN
        Class<TestClass> testClass = TestClass.class;

        // WHEN
        PrintableResult printableResult = PrintableResult.testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("Like with leading wildcard");

    }

}
