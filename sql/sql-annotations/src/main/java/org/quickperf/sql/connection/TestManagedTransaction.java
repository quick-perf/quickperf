/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

/**
 * The transaction that a test framework or the test class begins before the test method, and ends after it.
 */
public interface TestManagedTransaction {

    boolean isActive();

}
