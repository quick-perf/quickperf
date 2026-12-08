/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.dataaccess;

import io.agroal.api.AgroalDataSource;
import io.quarkus.agroal.DataSource;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.sql.annotation.ExpectSelect;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

// The data source "inactive" of application.properties is deactivated (quarkus.datasource.inactive.active=false). The
// extension transforms the class of the Agroal pool, and changes no bean: the application starts, and the data source
// stays inactive
@DisableQuickPerf
public class InactiveDataSourceTest {

    @QuarkusTest
    public static class AnInactiveDataSource {

        @Inject
        AgroalDataSource dataSource;

        // Instance: the way Quarkus recommends to inject a bean that may be inactive
        @Inject
        @DataSource("inactive")
        Instance<AgroalDataSource> inactiveDataSource;

        @ExpectSelect(1)
        @Test
        public void select_with_the_default_data_source_while_a_data_source_is_inactive() throws SQLException {
            try (Connection connection = dataSource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet resultSet = statement.executeQuery("select 1")) {
                assertThat(resultSet.next()).isTrue();
            }
        }

        // Fails with the exception of Quarkus for an inactive data source
        @Test
        public void get_a_connection_from_the_inactive_data_source() throws SQLException {
            try (Connection connection = inactiveDataSource.get().getConnection()) {
                assertThat(connection).isNotNull();
            }
        }

    }

    @Test
    public void should_start_the_application_with_an_inactive_data_source() {
        ScenarioResult result = QuarkusScenarios.run(AnInactiveDataSource.class);
        assertThat(result.isSuccessful("select_with_the_default_data_source_while_a_data_source_is_inactive"))
                .as(result.toString()).isTrue();
    }

    // The exception differs between Quarkus versions, with the same reason: in Quarkus 3.8 and 3.15, a
    // CreationException caused by a ConfigurationException; from Quarkus 3.20 on, an InactiveBeanException
    @Test
    public void should_keep_the_inactive_data_source_inactive() {
        ScenarioResult result = QuarkusScenarios.run(AnInactiveDataSource.class);
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(2);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isEqualTo(1);
        assertThat(result.getFailureOf("get_a_connection_from_the_inactive_data_source"))
                .contains("Datasource 'inactive' was deactivated through configuration properties.")
                .contains("configuration property 'quarkus.datasource.\"inactive\".active' to 'true'"
                        + " and configure datasource 'inactive'")
                .doesNotContain("[PERF]");
    }

}
