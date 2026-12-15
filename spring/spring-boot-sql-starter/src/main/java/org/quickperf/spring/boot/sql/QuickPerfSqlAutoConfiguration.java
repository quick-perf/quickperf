/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.boot.sql;

import org.quickperf.spring.sql.QuickPerfSqlConfig;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

import javax.sql.DataSource;

/**
 * Spring Boot 3 and 4 auto-configuration of {@code quick-perf-sql-spring-boot-starter}. It imports
 * {@code QuickPerfSqlConfig}, whose bean post-processor proxies the {@code DataSource} beans, so that the QuickPerf SQL
 * annotations can check the SQL statements. It applies when {@code spring-jdbc} is on the class path and the
 * application context has a {@code DataSource} bean.
 * <p>
 * Adding the starter to the test dependencies is enough: Spring Boot applies this auto-configuration, also in the
 * {@code @DataJpaTest}, {@code @JdbcTest}, {@code @DataJdbcTest} and {@code @JooqTest} test slices.
 */
// After DataSourceAutoConfiguration, so that @ConditionalOnBean finds the DataSource that it creates
@AutoConfiguration(afterName = {
        "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration", // Spring Boot 3
        "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration"  // Spring Boot 4
})
@ConditionalOnClass({ DataSource.class, EmbeddedDatabaseType.class })
@ConditionalOnBean(DataSource.class)
@Import(QuickPerfSqlConfig.class)
public class QuickPerfSqlAutoConfiguration {
}
