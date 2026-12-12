/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import com.anarsoft.vmlens.concurrent.junit.ConcurrentTestRunner;
import com.anarsoft.vmlens.concurrent.junit.ThreadCount;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.annotation.ExpectSelect;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(ConcurrentTestRunner.class)
public class SqlConcurrencyJUnit4Test {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class AClassHavingAMethodWithoutSqlPerformanceIssue extends SqlTestBaseJUnit4 {

        @ExpectSelect(1)
        @Test
        public void execute_one_select() {
            EntityManager em = emf.createEntityManager();
            Query query = em.createQuery("FROM " + Book.class.getCanonicalName());
            query.getResultList();
        }

    }
    
    @ThreadCount(100) @Test public void
    sql_performance_property_is_ok() {

        Class<?> testClass = AClassHavingAMethodWithoutSqlPerformanceIssue.class;

        PrintableResult printableResult = PrintableResult.testResult(testClass);

        assertThat(printableResult.failureCount()).isZero();

    }

}
