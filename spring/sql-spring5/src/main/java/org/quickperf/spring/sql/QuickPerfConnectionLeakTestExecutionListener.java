/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

import org.quickperf.sql.connection.PendingConnectionLeakChecks;
import org.quickperf.sql.connection.TestManagedTransaction;
import org.springframework.test.context.TestContext;
import org.springframework.test.context.support.AbstractTestExecutionListener;
import org.springframework.test.context.transaction.TestTransaction;

/**
 * For a test with a transaction managed by the Spring TestContext framework ({@code @Transactional} on the test class
 * or method), makes {@code @ExpectNoConnectionLeak} wait for the end of this transaction before looking for a leak:
 * Spring and Hibernate can keep a connection open until then.
 * <p>
 * Spring registers this listener with its default listeners. A test class that replaces the default listeners with
 * {@code @TestExecutionListeners} has to add it before {@code TransactionalTestExecutionListener}, or to use
 * {@code mergeMode = MergeMode.MERGE_WITH_DEFAULTS}. If a superclass replaces them, as
 * {@code AbstractTransactionalJUnit4SpringContextTests} does in Spring 4 and 5, the test class has to use this merge mode
 * with {@code inheritListeners = false}: Spring ignores the merge mode when the test class inherits listeners. Without
 * this listener, {@code @ExpectNoConnectionLeak} looks for a leak at the end of the test method.
 */
public class QuickPerfConnectionLeakTestExecutionListener extends AbstractTestExecutionListener {

    private static final TestManagedTransaction SPRING_TEST_TRANSACTION = new TestManagedTransaction() {
        @Override
        public boolean isActive() {
            return TestTransaction.isActive();
        }
    };

    /**
     * Before the 4000 of {@code TransactionalTestExecutionListener}: Spring calls the {@code after} methods in the
     * reverse order, so {@link #afterTestMethod(TestContext)} is called once the transaction has ended.
     */
    @Override
    public int getOrder() {
        return 3900;
    }

    @Override
    public void beforeTestMethod(TestContext testContext) {
        PendingConnectionLeakChecks.allowDuring(SPRING_TEST_TRANSACTION);
    }

    @Override
    public void afterTestMethod(TestContext testContext) {
        PendingConnectionLeakChecks.verifyAndClear();
    }

}
