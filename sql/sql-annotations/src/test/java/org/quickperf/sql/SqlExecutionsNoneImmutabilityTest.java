/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql;

import org.junit.Test;
import org.quickperf.issue.PerfIssue;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Defends the JVM-wide-shared {@link SqlExecutions#NONE} singleton against
 * cross-test contamination tagging. NONE is observed by every test that does
 * not produce SQL; tagging it would fail every test that subsequently reads
 * it.
 */
public class SqlExecutionsNoneImmutabilityTest {

    @Test public void
    marking_NONE_as_contaminated_should_be_a_no_op() {
        SqlExecutions.NONE.markCrossTestContamination();

        assertThat(SqlExecutions.NONE.hasCrossTestContamination()).isFalse();
    }

    @Test public void
    NONE_should_never_report_a_cross_test_contamination_issue() {
        SqlExecutions.NONE.markCrossTestContamination();

        assertThat(SqlExecutions.NONE.verifyRecord()).isSameAs(PerfIssue.NONE);
    }

}
