/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.quarkus.maven.dependency.ResolvedDependency;
import io.quarkus.maven.dependency.ResolvedDependencyBuilder;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

public class AgroalPoolTest {

    @Test
    public void should_proxy_the_pool_when_it_is_present() {
        assertThat(AgroalPool.canBeProxied(true, true, "3.8.6.1")).isTrue();
    }

    @Test
    public void should_proxy_nothing_without_jdbc_data_source() {
        assertThat(AgroalPool.canBeProxied(false, false, "3.8.6.1")).isFalse();
    }

    @Test
    public void should_fail_with_the_quarkus_version_when_the_agroal_extension_has_not_the_pool_class() {

        // WHEN
        Throwable throwable = catchThrowable(() -> AgroalPool.canBeProxied(false, true, "9.9.9"));

        // THEN
        assertThat(throwable).isInstanceOf(IllegalStateException.class);
        assertThat(throwable.getMessage()).contains("[QUICK PERF]")
                                          .contains("Quarkus 9.9.9")
                                          .contains(AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE)
                                          .contains("https://github.com/quick-perf/doc/wiki/Quarkus");

    }

    @Test
    public void should_find_the_version_of_the_agroal_pool() {
        assertThat(AgroalPool.versionAmong(Arrays.asList(dependency("io.agroal", "agroal-api", "2.4")
                                                       , dependency("io.agroal", "agroal-pool", "2.5"))))
                .isEqualTo("2.5");
    }

    @Test
    public void should_tell_when_the_version_of_the_agroal_pool_is_unknown() {
        assertThat(AgroalPool.versionAmong(Collections.<ResolvedDependency>emptyList()))
                .isEqualTo(AgroalPool.UNKNOWN_VERSION);
    }

    static ResolvedDependency dependency(String groupId, String artifactId, String version) {
        return ResolvedDependencyBuilder.newInstance()
                                        .setGroupId(groupId)
                                        .setArtifactId(artifactId)
                                        .setVersion(version)
                                        .build();
    }

}
