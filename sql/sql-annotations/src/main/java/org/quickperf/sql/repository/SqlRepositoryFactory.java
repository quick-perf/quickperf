/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.repository;

import org.quickperf.TestExecutionContext;

public class SqlRepositoryFactory {

    private SqlRepositoryFactory() {}

    public static SqlRepository getSqlRepository(TestExecutionContext testExecutionContext) {
        if(testExecutionContext.testExecutionUsesTwoJVMs()) {
            return new SqlFileRepository();
        }
        return new SqlMemoryRepository();
    }

}
