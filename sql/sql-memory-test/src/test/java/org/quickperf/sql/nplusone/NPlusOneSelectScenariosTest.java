/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import net.ttddyy.dsproxy.ExecutionInfo;
import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.listener.QueryExecutionListener;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import org.hibernate.SessionFactory;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.annotation.ExpectNoNPlusOneSelects;
import org.quickperf.sql.config.MemoryDataSourceBuilder;
import org.quickperf.sql.config.MemoryDatabaseHibernateDialect;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static java.util.stream.Collectors.joining;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;
import static org.quickperf.sql.config.HibernateConfigBuilder.anHibernateConfig;
import static org.quickperf.sql.config.PersistenceUnitInfoBuilder.aPersistenceUnitInfo;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

/**
 * Compares what {@link ExpectNoNPlusOneSelects} reports with the N+1 selects really executed by Hibernate.
 * <p>
 * Each scenario is executed with several numbers of rows. This is how a test verifies that a scenario is, or is not, an
 * N+1 select: the number of SELECT statements increases, or not, by at least one for each additional row.
 * <p>
 * The errors of the annotation are part of the scenarios: <code>missedBelow</code> and <code>alwaysMissed</code> for the
 * false negatives, <code>wronglyReported</code> and <code>wronglyReportedFrom</code> for the false positives. A better
 * detection makes these scenarios fail: they then have to be updated.
 */
@RunWith(Parameterized.class)
public class NPlusOneSelectScenariosTest {

    @Parameters(name = "{0}")
    public static List<Scenario> scenarios() {
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.addAll(LazyLoadingScenarios.all());
        scenarios.addAll(EagerLoadingScenarios.all());
        scenarios.addAll(StatementInALoopScenarios.all());
        scenarios.addAll(SecondLevelCacheScenarios.all());
        scenarios.addAll(NoNPlusOneSelectsScenarios.all());
        return scenarios;
    }

    @AfterClass
    public static void closeTheDatabases() {
        Database.closeAll();
    }

    private final Scenario scenario;

    public NPlusOneSelectScenariosTest(Scenario scenario) {
        this.scenario = scenario;
    }

    @Test public void
    should_execute_the_selects_of_the_scenario() {
        assertThat(execute(3).selects).isEqualTo(scenario.selectsWithThreeRows);
    }

    @Test public void
    should_execute_at_least_one_more_select_for_each_row_only_if_n_plus_one_selects() {
        int additionalSelects = execute(20).selects.size() - execute(10).selects.size();
        assertThat(additionalSelects >= 10)
                .as("From 10 to 20 rows, %s additional SELECTs", additionalSelects)
                .isEqualTo(scenario.nPlusOneSelects);
    }

    @Test public void
    should_report_n_plus_one_selects_as_described_in_the_scenario_with_the_default_threshold() {
        verifyAnswer(scenario.answerWithDefaultThreshold, WithDefaultThreshold.class);
    }

    @Test public void
    should_report_n_plus_one_selects_as_described_in_the_scenario_with_a_threshold_of_3() {
        verifyAnswer(scenario.answerWithThresholdOf3, WithThresholdOf3.class);
    }

    private void verifyAnswer(Answer answer, Class<? extends TestExecutingTheScenario> testClass) {
        for (int rows : answer.numbersOfRowsToVerify()) {
            Execution execution = Execution.of(scenario, rows, testClass);
            assertThat(execution.nPlusOneSelectsReported)
                    .as("N+1 selects reported with %s rows? %s %s", rows, howToFixIfUnexpected(execution), execution.selects)
                    .isEqualTo(answer.isReportedWith(rows));
        }
    }

    private String howToFixIfUnexpected(Execution execution) {
        if (execution.nPlusOneSelectsReported == scenario.nPlusOneSelects) {
            return "The detection is better than described: update the known error of the scenario"
                 + " (missedBelow, alwaysMissed, wronglyReported or wronglyReportedFrom).";
        }
        return "The detection is worse than described: this is a new "
             + (scenario.nPlusOneSelects ? "false negative." : "false positive.");
    }

    private Execution execute(int rows) {
        return Execution.of(scenario, rows, WithDefaultThreshold.class);
    }

    private static class Execution {

        // The test executing the scenario is executed by the current thread
        private static final ThreadLocal<Execution> CURRENT = new ThreadLocal<>();

        private final Scenario scenario;

        private final int rows;

        private final List<String> selects = new ArrayList<>();

        private boolean nPlusOneSelectsReported;

        private Execution(Scenario scenario, int rows) {
            this.scenario = scenario;
            this.rows = rows;
        }

        static Execution of(Scenario scenario, int rows, Class<? extends TestExecutingTheScenario> testClass) {
            Execution execution = new Execution(scenario, rows);
            CURRENT.set(execution);
            try {
                PrintableResult printableResult = testResult(testClass);
                execution.nPlusOneSelectsReported = printableResult.failureCount() > 0;
                if (execution.nPlusOneSelectsReported) {
                    assertThat(printableResult.toString())
                            .contains("Same SELECT types with different parameter values")
                            // An exception thrown by the scenario is displayed with the N+1 selects
                            .doesNotContain("FUNCTIONAL PROPERTY");
                }
                return execution;
            } finally {
                CURRENT.remove();
            }
        }

    }

    // QuickPerf only reads the annotations of the class declaring the test method
    @RunWith(QuickPerfJUnitRunner.class)
    public static class WithDefaultThreshold extends TestExecutingTheScenario {

        @Test
        @ExpectNoNPlusOneSelects
        public void execute_the_scenario() {
            executeTheScenario();
        }

    }

    @RunWith(QuickPerfJUnitRunner.class)
    public static class WithThresholdOf3 extends TestExecutingTheScenario {

        @Test
        @ExpectNoNPlusOneSelects(threshold = 3)
        public void execute_the_scenario() {
            executeTheScenario();
        }

    }

    public abstract static class TestExecutingTheScenario {

        private final Execution execution = Execution.CURRENT.get();

        private Database database;

        // The SQL statements of this method are not recorded
        @Before
        public void before() {

            database = execution.scenario.newDatabase ? new Database() : Database.takeEmptyOne();

            executeAndClose(em -> {
                em.getTransaction().begin();
                execution.scenario.data.execute(em, execution.rows);
                em.getTransaction().commit();
            });

            // Hibernate puts the inserted entities in the cache
            database.emptyCache();

            executeAndClose(em -> execution.scenario.cacheWarmUp.execute(em, execution.rows));

        }

        void executeTheScenario() {
            database.selectListener.selects = execution.selects;
            try {
                executeAndClose(em -> execution.scenario.code.execute(em, execution.rows));
            } finally {
                database.selectListener.selects = null;
            }
        }

        private void executeAndClose(Consumer<EntityManager> code) {
            EntityManager em = database.emf.createEntityManager();
            try {
                code.accept(em);
            } finally {
                em.close();
            }
        }

        @After
        public void after() throws SQLException {
            if (execution.scenario.newDatabase) {
                database.emf.close();
            } else {
                database.emptyAndGiveBack();
            }
        }

    }

    /** A database and its <code>EntityManagerFactory</code>, slow to create: the next execution uses them again. */
    private static class Database {

        private static final Queue<Database> EMPTY_DATABASES = new ConcurrentLinkedQueue<>();

        private final SelectListener selectListener = new SelectListener();

        private final DataSource dataSource = MemoryDataSourceBuilder.aDataSource().build();

        private final EntityManagerFactory emf = createEntityManagerFactory();

        static Database takeEmptyOne() {
            Database database = EMPTY_DATABASES.poll();
            return database == null ? new Database() : database;
        }

        void emptyCache() {
            emf.unwrap(SessionFactory.class).getCache().evictAllRegions();
        }

        void emptyAndGiveBack() throws SQLException {
            emptyCache();
            try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
                List<String> tables = new ArrayList<>();
                try (ResultSet resultSet = statement.executeQuery("SHOW TABLES")) {
                    while (resultSet.next()) {
                        tables.add(resultSet.getString(1));
                    }
                }
                statement.execute("SET REFERENTIAL_INTEGRITY FALSE");
                for (String table : tables) {
                    statement.execute("TRUNCATE TABLE " + table);
                }
                statement.execute("SET REFERENTIAL_INTEGRITY TRUE");
            }
            EMPTY_DATABASES.add(this);
        }

        static void closeAll() {
            for (Database database = EMPTY_DATABASES.poll(); database != null; database = EMPTY_DATABASES.poll()) {
                database.emf.close();
            }
        }

        private EntityManagerFactory createEntityManagerFactory() {
            DataSource dataSourceWithListener = ProxyDataSourceBuilder.create(dataSource)
                                                                      .listener(selectListener)
                                                                      .build();
            Properties properties = anHibernateConfig().build(MemoryDatabaseHibernateDialect.INSTANCE.getHibernateDialect());
            properties.put("javax.persistence.sharedCache.mode", "ENABLE_SELECTIVE");
            properties.put("hibernate.cache.use_query_cache", "true");
            properties.put("hibernate.cache.region.factory_class", InMemoryRegionFactory.class.getName());
            return new HibernatePersistenceProvider().createContainerEntityManagerFactory(
                      aPersistenceUnitInfo().build(aDataSourceBuilder().buildProxy(dataSourceWithListener), properties, Entities.ALL)
                    , new HashMap<>());
        }

    }

    // Independent from what QuickPerf records: QuickPerf does not count all these queries as SELECTs
    private static class SelectListener implements QueryExecutionListener {

        private static final Pattern FIRST_TABLE = Pattern.compile("\\bfrom\\s+(\\w+)", Pattern.CASE_INSENSITIVE);

        private List<String> selects;

        @Override
        public void beforeQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) { }

        @Override
        public void afterQuery(ExecutionInfo executionInfo, List<QueryInfo> queries) {
            if (selects == null) {
                return;
            }
            for (QueryInfo query : queries) {
                String sql = query.getQuery().trim().toLowerCase(Locale.ROOT);
                if (sql.startsWith("select") || sql.startsWith("with")) {
                    selects.add(firstTableOf(query) + paramValuesOf(query));
                }
            }
        }

        private String firstTableOf(QueryInfo query) {
            Matcher matcher = FIRST_TABLE.matcher(query.getQuery());
            return matcher.find() ? matcher.group(1) : query.getQuery();
        }

        private String paramValuesOf(QueryInfo query) {
            String values = query.getParametersList().stream()
                                 .flatMap(List::stream)
                                 .map(ParameterSetOperation::getArgs)
                                 .map(args -> args[1] instanceof byte[] ? "bytes " + new BigInteger((byte[]) args[1])
                                                                        : String.valueOf(args[1]))
                                 .collect(joining(", "));
            return values.isEmpty() ? "" : "(" + values + ")";
        }

    }

}
