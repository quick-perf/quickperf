/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.connection;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.quickperf.annotation.DisableQuickPerf;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;
import org.quickperf.quarkus.quarkustest.rest.PlayerResource;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ProfileConnection;
import org.quickperf.writer.WriterFactory;

import javax.sql.DataSource;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

// The stack traces of @ProfileConnection show the code of the application that gets and closes the connection. The
// elements of QuickPerf, before the Agroal pool, and those of the test framework, after the test method, are removed.
// The elements between them, of Hibernate ORM, ArC or Narayana for example, show how the application uses the
// connection, and their names differ between Quarkus versions: they are not checked.
@DisableQuickPerf
public class ProfileConnectionTest {

    private static final Path PROFILING_FOLDER = Paths.get("target", "quickperf-connection-profiling");

    private static final String SCENARIO_CLASS = ConnectionProfilingWithStackTraces.class.getName();

    private static final String GET_CONNECTION = "javax.sql.DataSource.getConnection()";

    private static final String CLOSE = "java.sql.Connection.close()";

    private static final String AGROAL_POOL_GET_CONNECTION = "io.agroal.pool.DataSource.getConnection";

    @QuarkusTest
    public static class ConnectionProfilingWithStackTraces {

        @Inject
        DataSource dataSource;

        @Inject
        PlayerService playerService;

        @ProfileConnection(displayStackTrace = true, writerFactory = DataSourceProfiling.class)
        @Test
        public void get_a_connection_from_the_data_source() throws SQLException {
            try (Connection connection = dataSource.getConnection()) {
                assertThat(connection.isValid(1)).isTrue();
            }
        }

        // Hibernate ORM gets the connection in a transaction started by an interceptor
        @ProfileConnection(displayStackTrace = true, writerFactory = ServiceProfiling.class)
        @Test
        public void get_a_connection_from_a_service() {
            assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
        }

        // The connection is obtained by a thread of the HTTP server, whose stack trace has no element of the test
        @ProfileConnection(displayStackTrace = true, writerFactory = RestEndpointProfiling.class)
        @Test
        public void get_a_connection_from_a_rest_endpoint() {
            given().when().get("/players").then().statusCode(200);
        }

    }

    public static class DataSourceProfiling implements WriterFactory {

        @Override
        public Writer buildWriter() throws IOException {
            return profilingFileWriter("data-source");
        }

    }

    public static class ServiceProfiling implements WriterFactory {

        @Override
        public Writer buildWriter() throws IOException {
            return profilingFileWriter("service");
        }

    }

    public static class RestEndpointProfiling implements WriterFactory {

        @Override
        public Writer buildWriter() throws IOException {
            return profilingFileWriter("rest-endpoint");
        }

    }

    private static Writer profilingFileWriter(String name) throws IOException {
        Files.createDirectories(PROFILING_FOLDER);
        return new FileWriter(PROFILING_FOLDER.resolve(name + ".txt").toFile());
    }

    // The scenario writes the files only if QuickPerf profiles the connections: the tests must not read the files of a
    // previous build. Only this class executes the scenario, and continuous testing executes no outer test
    @BeforeAll
    public static void deleteTheFilesOfAPreviousProfiling() throws IOException {
        if (Files.isDirectory(PROFILING_FOLDER)) {
            try (Stream<Path> files = Files.list(PROFILING_FOLDER)) {
                for (Path file : files.collect(Collectors.toList())) {
                    Files.delete(file);
                }
            }
        }
    }

    @Test
    public void should_profile_the_connections_of_a_quarkus_test_with_their_stack_traces() {

        // WHEN
        ScenarioResult result = QuarkusScenarios.run(ConnectionProfilingWithStackTraces.class);

        // THEN
        assertThat(result.getNumberOfTests()).as(result.toString()).isEqualTo(3);
        assertThat(result.getNumberOfFailures()).as(result.toString()).isZero();

    }

    @Test
    public void should_start_the_stack_trace_with_the_agroal_pool_and_end_it_with_the_test_method() throws IOException {

        // GIVEN
        QuarkusScenarios.run(ConnectionProfilingWithStackTraces.class);
        String testMethod = SCENARIO_CLASS + ".get_a_connection_from_the_data_source";

        // WHEN
        List<ConnectionEvent> events = readConnectionEvents("data-source");

        // THEN
        assertThat(descriptionsOf(events)).containsExactly(GET_CONNECTION, CLOSE);
        ConnectionEvent getConnection = events.get(0);
        assertThat(getConnection.firstMethod()).isEqualTo(AGROAL_POOL_GET_CONNECTION);
        assertThat(getConnection.lastMethod()).isEqualTo(testMethod);
        // The test method closes the connection
        assertThat(events.get(1).methods).containsExactly(testMethod);
        assertNoElementOfQuickPerfOrOfTheTestFramework(events);

    }

    @Test
    public void should_show_the_service_getting_the_connection_up_to_the_test_method() throws IOException {

        // GIVEN
        QuarkusScenarios.run(ConnectionProfilingWithStackTraces.class);
        String testMethod = SCENARIO_CLASS + ".get_a_connection_from_a_service";

        // WHEN
        List<ConnectionEvent> events = readConnectionEvents("service");

        // THEN
        assertThat(descriptionsOf(events)).containsExactly(GET_CONNECTION, CLOSE);
        ConnectionEvent getConnection = events.get(0);
        assertThat(getConnection.firstMethod()).isEqualTo(AGROAL_POOL_GET_CONNECTION);
        assertThat(getConnection.methods).contains(PlayerService.class.getName() + ".findPlayersWithTeamName");
        assertThat(getConnection.lastMethod()).isEqualTo(testMethod);
        // The interceptor of the transaction closes the connection when the service method returns
        assertThat(events.get(1).lastMethod()).isEqualTo(testMethod);
        assertNoElementOfQuickPerfOrOfTheTestFramework(events);

    }

    @Test
    public void should_show_the_rest_endpoint_getting_the_connection_in_a_thread_of_the_http_server() throws IOException {

        // GIVEN
        QuarkusScenarios.run(ConnectionProfilingWithStackTraces.class);

        // WHEN
        List<ConnectionEvent> events = readConnectionEvents("rest-endpoint");

        // THEN
        assertThat(descriptionsOf(events)).containsExactly(GET_CONNECTION, CLOSE);
        ConnectionEvent getConnection = events.get(0);
        assertThat(getConnection.firstMethod()).isEqualTo(AGROAL_POOL_GET_CONNECTION);
        assertThat(getConnection.methods).contains(PlayerService.class.getName() + ".findPlayersWithTeamName"
                                                 , PlayerResource.class.getName() + ".players");
        assertThat(events.get(1).methods).contains(PlayerResource.class.getName() + ".players");
        assertNoElementOfQuickPerfOrOfTheTestFramework(events);

    }

    private static void assertNoElementOfQuickPerfOrOfTheTestFramework(List<ConnectionEvent> events) {
        for (ConnectionEvent event : events) {
            for (String method : event.methods) {
                assertThat(method).as(event.toString())
                                  .doesNotStartWith("org.quickperf.sql.")
                                  .doesNotStartWith("org.quickperf.quarkus.sql.")
                                  .doesNotStartWith("net.ttddyy.dsproxy.")
                                  .doesNotStartWith("io.quarkus.test.junit.")
                                  .doesNotStartWith("org.junit.")
                                  .doesNotStartWith("org.quickperf.junit");
            }
        }
    }

    // An event of the connection profiling: "connection <id> - <description>", then one line per stack trace element
    private static class ConnectionEvent {

        private final String description;

        // The class and the method of each element, without the module and the source
        private final List<String> methods = new ArrayList<>();

        private final List<String> elements = new ArrayList<>();

        private ConnectionEvent(String description) {
            this.description = description;
        }

        private void addElement(String element) {
            elements.add(element);
            String method = element.substring(0, element.indexOf('('));
            methods.add(method.substring(method.lastIndexOf('/') + 1));
        }

        private String firstMethod() {
            assertThat(methods).as(toString()).isNotEmpty();
            return methods.get(0);
        }

        private String lastMethod() {
            assertThat(methods).as(toString()).isNotEmpty();
            return methods.get(methods.size() - 1);
        }

        @Override
        public String toString() {
            return description + System.lineSeparator() + String.join(System.lineSeparator(), elements);
        }

    }

    private static List<ConnectionEvent> readConnectionEvents(String profilingName) throws IOException {
        List<ConnectionEvent> events = new ArrayList<>();
        for (String line : Files.readAllLines(PROFILING_FOLDER.resolve(profilingName + ".txt"), StandardCharsets.UTF_8)) {
            if (line.startsWith("\t")) {
                events.get(events.size() - 1).addElement(line.trim());
            } else if (!line.isEmpty()) {
                events.add(new ConnectionEvent(line.replaceFirst("^connection \\S+ - ", "")));
            }
        }
        return events;
    }

    private static List<String> descriptionsOf(List<ConnectionEvent> events) {
        return events.stream().map(event -> event.description).collect(Collectors.toList());
    }

}
