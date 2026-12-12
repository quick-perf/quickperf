/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.junit5;

import org.opentest4j.TestAbortedException;

/**
 * Sent by the new JVM when JUnit aborted the test before QuickPerf invoked the test method, for example because an
 * assumption failed in a <code>@BeforeEach</code> or <code>@BeforeAll</code> method. Its cause is the abort. The test
 * JVM reports this abort without evaluating performance records, because no performance was recorded.
 */
class TestAbortedBeforeTestMethodInNewJvm extends TestAbortedException {

    private static final long serialVersionUID = 1L;

    TestAbortedBeforeTestMethodInNewJvm(Throwable abort) {
        super(abort.getMessage(), abort);
    }

}
