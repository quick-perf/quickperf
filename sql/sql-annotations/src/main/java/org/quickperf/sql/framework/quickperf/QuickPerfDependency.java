/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

public enum QuickPerfDependency {

      QUICKPERF_SPRING_BOOT_1_SQL_STARTER("quick-perf-springboot1-sql-starter")
    , QUICKPERF_SPRING_BOOT_2_SQL_STARTER("quick-perf-springboot2-sql-starter")
    , QUICKPERF_SQL_SPRING_BOOT_STARTER("quick-perf-sql-spring-boot-starter")
    , QUICKPERF_SQL_SPRING_4("quick-perf-sql-spring4")
    , QUICKPERF_SQL_SPRING_5("quick-perf-sql-spring5")
    , QUICKPERF_SQL_QUARKUS("quick-perf-sql-quarkus");

    private final String groupId = "org.quickperf";

    private final String artifactId;

    public String getArtifactId() {
        return artifactId;
    }

    QuickPerfDependency(String artifactId) {
        this.artifactId = artifactId;
    }

    String toMavenWithVersion() {
        return  "\t\t<dependency>" + System.lineSeparator() +
                "\t\t\t<groupId>" + groupId + "</groupId>" + System.lineSeparator() +
                "\t\t\t<artifactId>" + artifactId + "</artifactId>" + System.lineSeparator() +
                "\t\t\t<scope>test</scope>" + System.lineSeparator() +
                "\t\t</dependency>";
    }

    String toGradleWithVersion() {
        return "\t\ttestImplementation(\"" + groupId + ":" + artifactId + "\")";
    }

    String getMavenSearchLink() {
        return "https://search.maven.org/search?q=a:" + artifactId;
    }

    String formatForBuildTools() {
        return    "\t* Maven"
                + System.lineSeparator()
                + toMavenWithVersion()
                + System.lineSeparator()
                + "\t* Gradle"
                + System.lineSeparator()
                + toGradleWithVersion()
                + System.lineSeparator()
                + "\t* Other: " + getMavenSearchLink();
    }

}