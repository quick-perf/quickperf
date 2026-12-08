/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.devservices;

import io.quarkus.test.junit.QuarkusTestProfile;

import java.util.Collections;
import java.util.Map;

/**
 * Adds a data source of kind PostgreSQL, without URL: Quarkus Dev Services start a PostgreSQL container for it, with
 * Testcontainers. The data source is JDBC (quarkus-jdbc-postgresql) and reactive (quarkus-reactive-pg-client).
 * <p>
 * The kind of a data source is a build-time property: Quarkus builds the application again for a test profile, so it
 * takes this one into account. Declared in application.properties, it would require Docker and the PostgreSQL
 * extensions in every build; they are only in the testcontainers Maven profile.
 */
public class PostgreSqlDevServicesProfile implements QuarkusTestProfile {

    public static final String DATA_SOURCE_NAME = "postgresql";

    @Override
    public Map<String, String> getConfigOverrides() {
        return Collections.singletonMap("quarkus.datasource." + DATA_SOURCE_NAME + ".db-kind", "postgresql");
    }

}
