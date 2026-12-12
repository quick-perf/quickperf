/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datajdbctest;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// Spring Data JPA is also on the class path: the Spring Data JDBC repository of this aggregate needs @Table
@Table("PLAYER_DATA_JDBC_REPOSITORY_TEST")
public record DataJdbcPlayer(@Id Long id, String name) {
}
