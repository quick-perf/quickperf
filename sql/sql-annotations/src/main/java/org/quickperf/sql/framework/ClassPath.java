/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.quickperf.sql.framework.quickperf.QuickPerfDependency;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

public class ClassPath {

    public static final ClassPath INSTANCE = new ClassPath(System.getProperty("java.class.path")
                                                         , ClassPath.class.getClassLoader());

    private static final String HIBERNATE_CLASS = "org.hibernate.Session";

    private static final String SPRING_DATA_JPA_REPOSITORY = "org.springframework.data.jpa.repository.JpaRepository";

    private static final String MICRONAUT_DATA_JPA_REPOSITORY = "io.micronaut.data.jpa.repository.JpaRepository";

    // A class of Spring Data JDBC 3 and 4 only: the saveAll() of Spring Data JDBC 2 sends the INSERTs one by one
    private static final String SPRING_DATA_JDBC_3 = "org.springframework.data.jdbc.core.convert.QueryMapper";

    private static final String MICRONAUT_DATA_JDBC_REPOSITORY = "io.micronaut.data.jdbc.annotation.JdbcRepository";

    private static final String SPRING_TRANSACTION_MANAGER = "org.springframework.transaction.PlatformTransactionManager";

    private static final String PANACHE_REPOSITORY = "io.quarkus.hibernate.orm.panache.PanacheRepositoryBase";

    private static final String QUARKUS_CLASS = "io.quarkus.runtime.LaunchMode";

    private final String value;

    private final ClassLoader quickPerfClassLoader;

    ClassPath(String value, ClassLoader quickPerfClassLoader) {
        this.value = value;
        this.quickPerfClassLoader = quickPerfClassLoader;
    }

    public String getValue() {
        return value;
    }

    public boolean containsHibernate() {
        return value.contains("hibernate-core") || containsClass(HIBERNATE_CLASS);
    }

    public boolean containsSpringDataJpa() {
        return value.contains("spring-data-jpa");
    }

    /** @return true if the test can use a JpaRepository, which has flush(), saveAndFlush() and saveAll() */
    public boolean containsJpaRepository() {
        // Not from the names of the jars: micronaut-data-tx-hibernate, for example, has no repository
        return containsClass(SPRING_DATA_JPA_REPOSITORY) || containsClass(MICRONAUT_DATA_JPA_REPOSITORY);
    }

    /** @return true if the test can use a repository without JPA whose saveAll() can use a JDBC batch, depending on the database */
    public boolean containsJdbcRepository() {
        return containsClass(SPRING_DATA_JDBC_3) || containsClass(MICRONAUT_DATA_JDBC_REPOSITORY);
    }

    /** @return true if the test can use Hibernate ORM with Panache, which has flush(), persistAndFlush() and persist(Iterable) */
    public boolean containsPanache() {
        return containsClass(PANACHE_REPOSITORY);
    }

    public boolean containsSpringBoot() {
        return     value.contains("org.springframework.boot")
                || value.contains("spring-boot");
    }

    public boolean containsSpringBoot1() {
        return value.contains("spring-boot-1");
    }

    public boolean containsSpringBoot2() {
        return value.contains("spring-boot-2");
    }

    public boolean containsSpringBoot3() {
        return value.contains("spring-boot-3");
    }

    public boolean containsSpringBoot4() {
        return value.contains("spring-boot-4");
    }

    public boolean containsSpringCore() {
        return containsSpringframework() && value.contains("spring-core");
    }

    /** @return true if the test can use the transactions of Spring */
    public boolean containsSpringTx() {
        // Not from the name of the jar: java.class.path does not always contain it
        return containsClass(SPRING_TRANSACTION_MANAGER);
    }

    private boolean containsSpringframework() {
        return value.contains("springframework");
    }

    public boolean containsSpring4() {
        return containsSpringframework() && value.contains("spring-core-4");
    }

    public boolean containsSpring5() {
        return containsSpringframework() && value.contains("spring-core-5");
    }

    public boolean containsSpring6() {
        return containsSpringframework() && value.contains("spring-core-6");
    }

    public boolean containsSpring7() {
        return containsSpringframework() && value.contains("spring-core-7");
    }

    public boolean containsQuarkusCore() {
        return value.contains("quarkus-core") || containsClass(QUARKUS_CLASS);
    }

    // Under Surefire, java.class.path lists the jar of quick-perf-sql-quarkus, and the artifact id matches first. The
    // class is looked up where the artifact id is missing: under mvn quarkus:test (see containsClass), and where the
    // runtime module is a target/classes directory (a Maven reactor that stops before the package phase, an IDE).
    public boolean containsQuickPerfSqlQuarkus() {
        return     contains(QuickPerfDependency.QUICKPERF_SQL_QUARKUS)
                || containsClass(QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS);
    }

    public boolean containsMicronautData() {
        return value.contains("micronaut-data");
    }

    public boolean containsMicronautHibernateJpa() {
        return value.contains("micronaut-hibernate-jpa");
    }

    public boolean contains(QuickPerfDependency quickPerfDependency) {
        String quickPerfArtifactId = quickPerfDependency.getArtifactId();
        return value.contains(quickPerfArtifactId);
    }

    // Under mvn quarkus:test, java.class.path only holds the -dev.jar launcher of Quarkus. The class loader of QuickPerf
    // sees the jars listed by the manifest of this jar, those of Quarkus and the parent-first artifacts, but not the
    // other dependencies of the application, Hibernate and quick-perf-sql-quarkus included. These are visible to the
    // Quarkus class loaders, one of which is the context class loader while the tests run. It is read at each call,
    // because continuous testing creates new class loaders at each run.
    // In a JVM started by QuickPerf for a test, java.class.path can also be a jar whose manifest lists the class path.
    private boolean containsClass(String className) {
        return    isLoadable(className, quickPerfClassLoader)
               || isLoadable(className, Thread.currentThread().getContextClassLoader());
    }

    // Without initializing the class: its static initializer could have side effects
    private static boolean isLoadable(String className, ClassLoader classLoader) {
        if (classLoader == null) {
            return false;
        }
        try {
            Class.forName(className, false, classLoader);
            return true;
        } catch (ClassNotFoundException | LinkageError | RuntimeException e) {
            // Detecting a framework must never fail the report of a test
            return false;
        }
    }

}
