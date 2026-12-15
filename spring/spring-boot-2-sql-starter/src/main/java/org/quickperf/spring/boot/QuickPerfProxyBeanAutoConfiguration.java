/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.boot;

import org.quickperf.spring.sql.QuickPerfSqlConfig;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

import org.springframework.context.annotation.Import;

/**
 * Spring Boot 2 auto-configuration of {@code quick-perf-springboot2-sql-starter}. It imports
 * {@code QuickPerfSqlConfig}, whose bean post-processor proxies the {@code DataSource} beans, so that the QuickPerf SQL
 * annotations can check the SQL statements. It applies when {@code spring-jdbc} is on the class path and the
 * application context has a {@code DataSource} bean.
 * <p>
 * Adding the starter to the test dependencies is enough: Spring Boot applies this auto-configuration, also in the
 * {@code @DataJpaTest}, {@code @JdbcTest}, {@code @DataJdbcTest} and {@code @JooqTest} test slices. Spring Boot 3 and 4
 * do not apply it: use {@code quick-perf-sql-spring-boot-starter} instead.
 */
@ConditionalOnClass({ DataSource.class, EmbeddedDatabaseType.class })
@ConditionalOnBean(DataSource.class)
@AutoConfigureAfter(DataSourceAutoConfiguration.class)
@Import(QuickPerfSqlConfig.class)
public class QuickPerfProxyBeanAutoConfiguration {
}
