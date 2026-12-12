/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng;

import org.testng.Assert;
import org.testng.annotations.Test;

public class TestNGMethodFailing {

    @Test
    public void a_failing_test() {
        Assert.assertEquals(true, false);
    }

}
