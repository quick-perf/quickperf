/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.annotation.EnableLikeWithLeadingWildcard;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class DisableAnnotationTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class TestClass extends SqlTestBaseJUnit4 {

        @EnableLikeWithLeadingWildcard
        @Test
        public void execute_select_who_started_with_like_wildcard() {

            EntityManager em = emf.createEntityManager();

            Query nativeQuery = em.createNativeQuery("SELECT * FROM Book b WHERE b.title LIKE  '%Ja'");

            nativeQuery.getResultList();

        }

    }

    @Test public void
    an_annotation_can_disable_another_one() {

        // GIVEN
        Class<?> testClass = TestClass.class;
        // @DisableLikeWithLeadingWildcard is applied on each test (see QuickPerfConfiguration class).

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isZero();

    }

}
