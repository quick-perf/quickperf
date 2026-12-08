/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.quarkus.maven.dependency.ResolvedDependency;

import java.util.Collection;

final class QuickPerfJUnitExtensions {

    private static final String QUICK_PERF_JUNIT_5 = "quick-perf-junit5";

    private static final String QUICK_PERF_JUNIT_6 = "quick-perf-junit6";

    private QuickPerfJUnitExtensions() { }

    /**
     * @return null if exactly one QuickPerf JUnit extension is among the dependencies
     */
    static String warningFor(Collection<ResolvedDependency> dependencies) {
        boolean junit5Extension = contains(dependencies, QUICK_PERF_JUNIT_5);
        boolean junit6Extension = contains(dependencies, QUICK_PERF_JUNIT_6);
        if (junit5Extension && junit6Extension) {
            return "[QUICK PERF] Both quick-perf-junit5 and quick-perf-junit6 are on the class path: keep only one."
                 + " Quarkus enables the autodetection of the JUnit extensions, which registers both,"
                 + " and quick-perf-junit6 then fails the tests, unless quick-perf-junit5 is excluded from the"
                 + " autodetection with junit.jupiter.extensions.autodetection.exclude=org.quickperf.junit5.*."
                 + " Keep quick-perf-junit6 with JUnit 6 (Quarkus 3.31 and later), quick-perf-junit5 before.";
        }
        if (!junit5Extension && !junit6Extension) {
            return "[QUICK PERF] quick-perf-sql-quarkus records the SQL statements, but no QuickPerf JUnit extension"
                 + " is on the class path to check the QuickPerf annotations: the tests check nothing."
                 + " Add the org.quickperf:quick-perf-junit6 test dependency with JUnit 6 (Quarkus 3.31 and later),"
                 + " org.quickperf:quick-perf-junit5 before.";
        }
        return null;
    }

    private static boolean contains(Collection<ResolvedDependency> dependencies, String quickPerfArtifactId) {
        for (ResolvedDependency dependency : dependencies) {
            if ("org.quickperf".equals(dependency.getGroupId())
             && quickPerfArtifactId.equals(dependency.getArtifactId())) {
                return true;
            }
        }
        return false;
    }

}
