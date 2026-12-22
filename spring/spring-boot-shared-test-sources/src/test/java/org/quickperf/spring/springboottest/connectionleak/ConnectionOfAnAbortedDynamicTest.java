/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.connectionleak;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectNoConnectionLeak;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;

/**
 * The dynamic test shares the test transaction of its test factory, and is aborted before it closes the connection.
 */
@SpringBootGeneration.QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@Import(TwoDataSources.class)
@Transactional
@ExpectNoConnectionLeak
public class ConnectionOfAnAbortedDynamicTest {

    @Autowired
    @Qualifier("secondDataSource")
    private DataSource secondDataSource;

    @TestFactory
    DynamicTest should_be_aborted() {
        return DynamicTest.dynamicTest("aborted dynamic test", () -> {
            Connection connection = secondDataSource.getConnection();
            Assumptions.assumeTrue(false, "assumption failing in a dynamic test");
            connection.close();
        });
    }

}
