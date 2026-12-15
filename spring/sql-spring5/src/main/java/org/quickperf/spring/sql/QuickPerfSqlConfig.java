/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


/**
 * Spring configuration declaring {@link QuickPerfProxyBeanPostProcessor}, which proxies the {@code DataSource} beans so
 * that the QuickPerf SQL annotations can check the SQL statements. With Spring Boot, the QuickPerf SQL starter imports
 * it. Without Spring Boot, add it to the configuration classes of the test context, for example with
 * {@code @ContextConfiguration(classes = {AppConfig.class, QuickPerfSqlConfig.class})}, or put
 * {@code @Import(QuickPerfSqlConfig.class)} on a {@code @Configuration} class of the test context: without Spring Boot,
 * {@code @Import} on the test class has no effect.
 */
@Configuration
public class QuickPerfSqlConfig {

    /**
     * Declares the bean post-processor proxying the {@code DataSource} beans. The method is static, so that Spring
     * creates the bean post-processor without creating this configuration class first.
     *
     * @return the bean post-processor proxying the {@code DataSource} beans
     */
    @Bean
    public static QuickPerfProxyBeanPostProcessor quickPerfProxyBeanPostProcessor() {
        return new QuickPerfProxyBeanPostProcessor();
    }

}
