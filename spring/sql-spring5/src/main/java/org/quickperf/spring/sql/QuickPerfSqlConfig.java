/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class QuickPerfSqlConfig {

    @Bean
    public static QuickPerfProxyBeanPostProcessor quickPerfProxyBeanPostProcessor() {
        return new QuickPerfProxyBeanPostProcessor();
    }

}
