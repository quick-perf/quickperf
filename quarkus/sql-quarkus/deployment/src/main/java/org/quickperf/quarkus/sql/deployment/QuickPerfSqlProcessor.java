/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import io.quarkus.bootstrap.classloading.QuarkusClassLoader;
import io.quarkus.builder.Version;
import io.quarkus.deployment.Capabilities;
import io.quarkus.deployment.Capability;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.BytecodeTransformerBuildItem;
import io.quarkus.deployment.builditem.FeatureBuildItem;
import io.quarkus.deployment.builditem.LaunchModeBuildItem;
import io.quarkus.deployment.pkg.builditem.CurateOutcomeBuildItem;
import io.quarkus.maven.dependency.ResolvedDependency;
import io.quarkus.runtime.LaunchMode;
import org.jboss.logging.Logger;

import java.util.Collection;

class QuickPerfSqlProcessor {

    private static final Logger LOGGER = Logger.getLogger(QuickPerfSqlProcessor.class);

    private static final String FEATURE = "quickperf-sql";

    // QuickPerf checks nothing without its JUnit extension, and quick-perf-junit6 fails the tests when both are
    // present: both are registered by the autodetection of the JUnit extensions, which Quarkus enables.
    // Checked here because Quarkus always executes this build step: it executes a build step only if a build item
    // it produces is needed.
    @BuildStep
    FeatureBuildItem feature(LaunchModeBuildItem launchMode, CurateOutcomeBuildItem curateOutcome) {
        if (launchMode.getLaunchMode() == LaunchMode.TEST) {
            Collection<ResolvedDependency> dependencies = curateOutcome.getApplicationModel().getDependencies();
            String warning = QuickPerfJUnitExtensions.warningFor(dependencies);
            if (warning != null) {
                LOGGER.warn(warning);
            }
        }
        return new FeatureBuildItem(FEATURE);
    }

    // In test mode only: the connections handed out by the Agroal pool, the pool behind every JDBC data source of
    // Quarkus, become QuickPerf proxies. Continuous testing also builds the tested application in test mode.
    @BuildStep
    void proxyTheConnectionsOfTheAgroalPool(LaunchModeBuildItem launchMode
                                          , Capabilities capabilities
                                          , CurateOutcomeBuildItem curateOutcome
                                          , BuildProducer<BytecodeTransformerBuildItem> bytecodeTransformers) {
        if (launchMode.getLaunchMode() != LaunchMode.TEST) {
            return;
        }
        boolean agroalPoolPresent = QuarkusClassLoader.isClassPresentAtRuntime(AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE);
        boolean agroalExtensionPresent = capabilities.isPresent(Capability.AGROAL);
        if (!AgroalPool.canBeProxied(agroalPoolPresent, agroalExtensionPresent, Version.getVersion())) {
            return;
        }
        Collection<ResolvedDependency> dependencies = curateOutcome.getApplicationModel().getDependencies();
        String agroalVersion = AgroalPool.versionAmong(dependencies);
        bytecodeTransformers.produce(new BytecodeTransformerBuildItem(AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE
                , (className, classVisitor) -> new AgroalPoolVisitor(classVisitor, agroalVersion)));
    }

}
