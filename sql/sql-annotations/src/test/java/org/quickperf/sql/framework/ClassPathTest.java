/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.quickperf.sql.framework.quickperf.QuickPerfSqlQuarkus;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class ClassPathTest {

    // Under mvn quarkus:test, java.class.path only holds this jar
    private static final String QUARKUS_DEV_JAR = "/projects/app/target/app-1.0.0-SNAPSHOT-dev.jar";

    private static final String QUARKUS_CLASS = "io.quarkus.runtime.LaunchMode";

    private static final String HIBERNATE_CLASS = "org.hibernate.Session";

    private static final String QUICKPERF_SQL_QUARKUS_CLASS = QuickPerfSqlQuarkus.CONNECTION_PROXYING_CLASS;

    private static final String SPRING_CORE_CLASS = "org.springframework.core.SpringVersion";

    private static final String SPRING_TX_CLASS = "org.springframework.transaction.PlatformTransactionManager";

    private ClassLoader initialContextClassLoader;

    @Before public void
    save_the_context_class_loader() {
        initialContextClassLoader = Thread.currentThread().getContextClassLoader();
    }

    @After public void
    restore_the_context_class_loader() {
        Thread.currentThread().setContextClassLoader(initialContextClassLoader);
    }

    // As a Quarkus class loader, which sees the dependencies of the application
    @Test public void
    should_find_quarkus_hibernate_and_quick_perf_sql_quarkus_with_the_context_class_loader_if_java_class_path_only_holds_the_quarkus_dev_jar() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderOfEmptyClasses());
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses(QUARKUS_CLASS
                                                                                 , HIBERNATE_CLASS
                                                                                 , QUICKPERF_SQL_QUARKUS_CLASS));

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsHibernate = classPath.containsHibernate();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isTrue();
        assertThat(containsHibernate).isTrue();
        assertThat(containsQuickPerfSqlQuarkus).isTrue();

    }

    // As the system class loader under mvn quarkus:test, which sees the jars listed by the manifest of the -dev.jar
    @Test public void
    should_find_quarkus_with_the_class_loader_of_quick_perf_if_java_class_path_only_holds_the_quarkus_dev_jar() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderOfEmptyClasses(QUARKUS_CLASS));
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsHibernate = classPath.containsHibernate();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isTrue();
        assertThat(containsHibernate).isFalse();
        assertThat(containsQuickPerfSqlQuarkus).isFalse();

    }

    // In a Maven reactor, the runtime module of the extension is a directory of the class path
    @Test public void
    should_find_quick_perf_sql_quarkus_with_the_class_loader_of_quick_perf_if_its_path_does_not_contain_its_artifact_id() {

        // GIVEN
        String javaClassPath = "/projects/quickperf/quarkus/sql-quarkus/runtime/target/classes";
        ClassPath classPath = new ClassPath(javaClassPath, new ClassLoaderOfEmptyClasses(QUICKPERF_SQL_QUARKUS_CLASS));
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // WHEN
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuickPerfSqlQuarkus).isTrue();

    }

    @Test public void
    should_find_quarkus_and_quick_perf_sql_quarkus_from_the_names_of_their_jars() {

        // GIVEN
        String javaClassPath = "/m2/io/quarkus/quarkus-core/3.8.6.1/quarkus-core-3.8.6.1.jar"
                             + ":/m2/org/quickperf/quick-perf-sql-quarkus/1.1.1/quick-perf-sql-quarkus-1.1.1.jar";
        ClassPath classPath = new ClassPath(javaClassPath, new ClassLoaderOfEmptyClasses());
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isTrue();
        assertThat(containsQuickPerfSqlQuarkus).isTrue();

    }

    @Test public void
    should_find_spring_tx_in_a_maven_repository() {

        // GIVEN
        String springCore = "/m2/org/springframework/spring-core/6.1.6/spring-core-6.1.6.jar";
        String springTx = "/m2/org/springframework/spring-tx/6.1.6/spring-tx-6.1.6.jar";
        ClassLoader springCoreOnly = new ClassLoaderOfEmptyClasses(SPRING_CORE_CLASS);
        ClassLoader springCoreAndTx = new ClassLoaderOfEmptyClasses(SPRING_CORE_CLASS, SPRING_TX_CLASS);
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // THEN
        assertThat(new ClassPath(springCore, springCoreOnly).containsSpringTx()).isFalse();
        assertThat(new ClassPath(springCore + ":" + springTx, springCoreAndTx).containsSpringTx()).isTrue();

    }

    @Test public void
    should_find_spring_tx_if_only_the_context_class_loader_sees_it() {

        // GIVEN
        ClassPath classPath = new ClassPath("/app/launcher.jar", new ClassLoaderOfEmptyClasses());
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses(SPRING_TX_CLASS));

        // WHEN
        boolean containsSpringTx = classPath.containsSpringTx();

        // THEN
        assertThat(containsSpringTx).isTrue();

    }

    @Test public void
    should_find_a_jpa_repository_of_spring_data_or_of_micronaut_data_only_if_its_class_exists() {

        // GIVEN
        // The transactions of Micronaut Data, without its repositories
        String jar = "/m2/io/micronaut/data/micronaut-data-tx-hibernate/4.7.1/micronaut-data-tx-hibernate-4.7.1.jar";
        ClassLoader springData = new ClassLoaderOfEmptyClasses("org.springframework.data.jpa.repository.JpaRepository");
        ClassLoader micronautData = new ClassLoaderOfEmptyClasses("io.micronaut.data.jpa.repository.JpaRepository");
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // THEN
        assertThat(new ClassPath(jar, springData).containsJpaRepository()).isTrue();
        assertThat(new ClassPath(jar, micronautData).containsJpaRepository()).isTrue();
        assertThat(new ClassPath(jar, new ClassLoaderOfEmptyClasses(HIBERNATE_CLASS)).containsJpaRepository()).isFalse();

    }

    @Test public void
    should_find_a_jdbc_repository_only_if_its_save_all_method_can_use_a_jdbc_batch() {

        // GIVEN
        String jar = "/m2/a.jar";
        ClassLoader springDataJdbc2 = new ClassLoaderOfEmptyClasses("org.springframework.data.jdbc.repository.config.EnableJdbcRepositories");
        ClassLoader springDataJdbc3 = new ClassLoaderOfEmptyClasses("org.springframework.data.jdbc.repository.config.EnableJdbcRepositories"
                                                                  , "org.springframework.data.jdbc.core.convert.QueryMapper");
        ClassLoader micronautData = new ClassLoaderOfEmptyClasses("io.micronaut.data.jdbc.annotation.JdbcRepository");
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses());

        // THEN
        assertThat(new ClassPath(jar, springDataJdbc2).containsJdbcRepository()).isFalse();
        assertThat(new ClassPath(jar, springDataJdbc3).containsJdbcRepository()).isTrue();
        assertThat(new ClassPath(jar, micronautData).containsJdbcRepository()).isTrue();

    }

    @Test public void
    should_not_find_quick_perf_sql_quarkus_if_neither_java_class_path_nor_a_class_loader_has_it() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderOfEmptyClasses(QUARKUS_CLASS));
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses(QUARKUS_CLASS));

        // WHEN
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuickPerfSqlQuarkus).isFalse();

    }

    @Test public void
    should_not_find_a_class_without_class_loaders() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, null);
        Thread.currentThread().setContextClassLoader(null);

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();

        // THEN
        assertThat(containsQuarkusCore).isFalse();

    }

    // Detecting a framework must never fail the report of a test
    @Test public void
    should_not_find_a_class_if_the_context_class_loader_fails_with_an_unchecked_exception() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderOfEmptyClasses());
        Thread.currentThread().setContextClassLoader(new ClassLoaderFailingWithAnIllegalStateException());

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsHibernate = classPath.containsHibernate();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isFalse();
        assertThat(containsHibernate).isFalse();
        assertThat(containsQuickPerfSqlQuarkus).isFalse();

    }

    // The definition of a class whose superclass or super-interface cannot be loaded fails with NoClassDefFoundError
    @Test public void
    should_not_find_a_class_whose_superclass_cannot_be_loaded() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderOfEmptyClasses());
        ClassLoader contextClassLoader = ClassLoaderOfEmptyClasses.whoseClassesExtendAMissingClass(QUARKUS_CLASS
                                                                                                , HIBERNATE_CLASS
                                                                                                , QUICKPERF_SQL_QUARKUS_CLASS);
        Thread.currentThread().setContextClassLoader(contextClassLoader);

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsHibernate = classPath.containsHibernate();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isFalse();
        assertThat(containsHibernate).isFalse();
        assertThat(containsQuickPerfSqlQuarkus).isFalse();

    }

    @Test public void
    should_find_a_class_with_the_context_class_loader_if_the_class_loader_of_quick_perf_fails() {

        // GIVEN
        ClassPath classPath = new ClassPath(QUARKUS_DEV_JAR, new ClassLoaderFailingWithAnIllegalStateException());
        Thread.currentThread().setContextClassLoader(new ClassLoaderOfEmptyClasses(QUARKUS_CLASS
                                                                                 , HIBERNATE_CLASS
                                                                                 , QUICKPERF_SQL_QUARKUS_CLASS));

        // WHEN
        boolean containsQuarkusCore = classPath.containsQuarkusCore();
        boolean containsHibernate = classPath.containsHibernate();
        boolean containsQuickPerfSqlQuarkus = classPath.containsQuickPerfSqlQuarkus();

        // THEN
        assertThat(containsQuarkusCore).isTrue();
        assertThat(containsHibernate).isTrue();
        assertThat(containsQuickPerfSqlQuarkus).isTrue();

    }

    // Defines empty classes with the given names. Its parent is the bootstrap class loader: it sees no other class of
    // the test class path.
    private static class ClassLoaderOfEmptyClasses extends ClassLoader {

        private final String superclassName;

        private final Set<String> classNames;

        ClassLoaderOfEmptyClasses(String... classNames) {
            this(Object.class.getName(), classNames);
        }

        private ClassLoaderOfEmptyClasses(String superclassName, String[] classNames) {
            super(null);
            this.superclassName = superclassName;
            this.classNames = new HashSet<>(Arrays.asList(classNames));
        }

        // This class loader does not find the superclass of these classes
        static ClassLoaderOfEmptyClasses whoseClassesExtendAMissingClass(String... classNames) {
            return new ClassLoaderOfEmptyClasses("org.example.MissingSuperclass", classNames);
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            if (!classNames.contains(name)) {
                throw new ClassNotFoundException(name);
            }
            byte[] classFile = buildClassFileOfAnEmptyClass(name, superclassName);
            return defineClass(name, classFile, 0, classFile.length);
        }

        // A public class extending the given class, without field or method: see chapter 4 of the Java Virtual Machine
        // Specification
        private static byte[] buildClassFileOfAnEmptyClass(String className, String superclassName) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream classFile = new DataOutputStream(bytes);
            try {
                classFile.writeInt(0xCAFEBABE);
                classFile.writeShort(0);                                // Minor version
                classFile.writeShort(51);                               // Major version: Java 7
                classFile.writeShort(5);                                // Constant pool count: entries 1 to 4
                classFile.writeByte(7);                                 // 1: Class, whose name is entry 2
                classFile.writeShort(2);
                classFile.writeByte(1);                                 // 2: Utf8
                classFile.writeUTF(className.replace('.', '/'));
                classFile.writeByte(7);                                 // 3: Class, whose name is entry 4
                classFile.writeShort(4);
                classFile.writeByte(1);                                 // 4: Utf8
                classFile.writeUTF(superclassName.replace('.', '/'));
                classFile.writeShort(0x0021);                           // ACC_PUBLIC | ACC_SUPER
                classFile.writeShort(1);                                // This class
                classFile.writeShort(3);                                // Super class
                classFile.writeShort(0);                                // Interfaces
                classFile.writeShort(0);                                // Fields
                classFile.writeShort(0);                                // Methods
                classFile.writeShort(0);                                // Attributes
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            return bytes.toByteArray();
        }

    }

    // As a class loader in an unexpected state
    private static class ClassLoaderFailingWithAnIllegalStateException extends ClassLoader {

        ClassLoaderFailingWithAnIllegalStateException() {
            super(null);
        }

        @Override
        public Class<?> loadClass(String name) {
            throw new IllegalStateException("This class loader cannot load " + name);
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) {
            throw new IllegalStateException("This class loader cannot load " + name);
        }

    }

}
