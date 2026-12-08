/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.quarkus.maven.dependency.ResolvedDependency;

import java.util.Collection;

final class AgroalPool {

    static final String UNKNOWN_VERSION = "unknown version";

    private AgroalPool() { }

    /**
     * @throws IllegalStateException if Quarkus has its JDBC data sources (the Agroal extension) but not the Agroal pool
     * class whose connections QuickPerf proxies: QuickPerf would otherwise silently record no SQL statement
     */
    static boolean canBeProxied(boolean agroalPoolPresent, boolean agroalExtensionPresent, String quarkusVersion) {
        if (agroalPoolPresent) {
            return true;
        }
        if (agroalExtensionPresent) {
            throw new IllegalStateException(
                    "[QUICK PERF] quick-perf-sql-quarkus cannot record the SQL statements of this application:"
                  + " Quarkus " + quarkusVersion + " has the Agroal extension (JDBC data sources) but not the class "
                  + AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE + ", the pool whose connections QuickPerf proxies."
                  + " This Quarkus version is not supported."
                  + " The supported versions are listed on https://github.com/quick-perf/doc/wiki/Quarkus");
        }
        // No JDBC data source: nothing to proxy
        return false;
    }

    static String versionAmong(Collection<ResolvedDependency> dependencies) {
        for (ResolvedDependency dependency : dependencies) {
            if ("io.agroal".equals(dependency.getGroupId()) && "agroal-pool".equals(dependency.getArtifactId())) {
                return dependency.getVersion();
            }
        }
        return UNKNOWN_VERSION;
    }

}
