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
package org.quickperf.spring.springboottest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.quickperf.spring.boot.QuickPerfProxyBeanAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.data.jdbc.test.autoconfigure.AutoConfigureDataJdbc;
import org.springframework.boot.data.jpa.test.autoconfigure.AutoConfigureDataJpa;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureJdbc;
import org.springframework.boot.jooq.test.autoconfigure.AutoConfigureJooq;

import static org.assertj.core.api.Assertions.assertThat;

// The tests of the slices cannot show that the starter is registered for @AutoConfigureDataJpa and
// @AutoConfigureDataJdbc: Spring Boot 4 meta-annotates them with @AutoConfigureJdbc, which imports the starter too.
// ImportCandidates reads the META-INF/spring/<annotation>.imports files of one annotation, as Spring Boot does.
class SpringBoot4StarterRegistrationTest {

    @ParameterizedTest
    @ValueSource(classes = {
            AutoConfiguration.class
          , AutoConfigureJdbc.class
          , AutoConfigureDataJdbc.class
          , AutoConfigureDataJpa.class
          , AutoConfigureJooq.class
    })
    void should_register_the_auto_configuration_of_the_starter_for(Class<?> annotation) {

        // WHEN
        ImportCandidates importCandidates = ImportCandidates.load(annotation, getClass().getClassLoader());

        // THEN
        assertThat(importCandidates.getCandidates())
                .contains(QuickPerfProxyBeanAutoConfiguration.class.getName());

    }

}
