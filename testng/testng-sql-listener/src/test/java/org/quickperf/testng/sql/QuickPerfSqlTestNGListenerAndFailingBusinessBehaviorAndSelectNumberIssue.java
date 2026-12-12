/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng.sql;

import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.testng.QuickPerfSqlTestNGListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners({QuickPerfSqlTestNGListener.class})
public class QuickPerfSqlTestNGListenerAndFailingBusinessBehaviorAndSelectNumberIssue {

    @ExpectSelect(1)
    @Test
    public void a_failing_test() {
        Assert.assertEquals(true, false);
    }


}
