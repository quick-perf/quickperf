/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.JUnit5Tests;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;

public class GlobalAnnotationJUnit5Test {

    @QuickPerfUnderTest
    public static class ClassToTestGlobalAnnotation extends SqlTestBaseJUnit5 {

        @Test
        public void execute_one_statement_containing_a_like_with_a_leading_wildcard() {
            EntityManager em = emf.createEntityManager();
            Query nativeQuery = em.createNativeQuery("SELECT * FROM Book b WHERE b.title LIKE  '%Ja'");
            nativeQuery.getResultList();
        }

    }

    @Test
    public void should_apply_global_annotation() {

        // GIVEN
        Class<?> testClass = ClassToTestGlobalAnnotation.class;
        JUnit5Tests jUnit5Tests = JUnit5Tests.createInstance(testClass);

        // WHEN
        JUnit5Tests.JUnit5TestsResult jUnit5TestsResult = jUnit5Tests.run();

        // THEN
        assertThat(jUnit5TestsResult.getNumberOfFailures()).isOne();

        String errorReport = jUnit5TestsResult.getErrorReport();
        assertThat(errorReport).contains("Like with leading wildcard");

    }

}
