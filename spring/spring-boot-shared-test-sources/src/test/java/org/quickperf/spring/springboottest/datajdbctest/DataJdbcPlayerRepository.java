/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.datajdbctest;

import org.springframework.data.repository.ListCrudRepository;

public interface DataJdbcPlayerRepository extends ListCrudRepository<DataJdbcPlayer, Long> {
}
