/*
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * Copyright 2019-2022 the original author or authors.
 */
package org.quickperf.spring.springboottest.datajdbctest;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// Spring Data JPA is also on the class path: the Spring Data JDBC repository of this aggregate needs @Table
@Table("PLAYER_DATA_JDBC_REPOSITORY_TEST")
public record DataJdbcPlayer(@Id Long id, String name) {
}
