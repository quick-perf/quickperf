/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org. quickperf.sql.framework;

import org.quickperf.sql.framework.quickperf.QuickPerfDependency;

public class ClassPath {

    public static final ClassPath INSTANCE = new ClassPath();

    private final String value;

    private ClassPath() {
        this.value = System.getProperty("java.class.path");
    }

    public String getValue() {
        return value;
    }

    public boolean containsHibernate() {
        return value.contains("hibernate-core");
    }

    public boolean containsSpringDataJpa() {
        return value.contains("spring-data-jpa");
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
        return value.contains("quarkus-core");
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

}
