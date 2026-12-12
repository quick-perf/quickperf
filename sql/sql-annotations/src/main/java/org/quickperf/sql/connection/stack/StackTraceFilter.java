/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

public interface StackTraceFilter {

    PositionsFiltering filter(StackTraceElement[] stackElements);

}
