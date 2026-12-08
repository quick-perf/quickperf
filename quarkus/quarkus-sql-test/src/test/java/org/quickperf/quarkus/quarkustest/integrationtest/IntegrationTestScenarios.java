/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.integrationtest;

import org.quickperf.quarkus.quarkustest.QuarkusScenarios;
import org.quickperf.quarkus.quarkustest.QuarkusScenarios.ScenarioResult;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Executes the <code>@QuarkusIntegrationTest</code> scenarios with QuarkusScenarios, each one starting the packaged
 * application in a new process.
 * <p>
 * With quarkus.http.test-port=0, the application listens on a random port, which Quarkus reads from its logs. Quarkus
 * 3.8 to 3.27 at least then set the system properties quarkus.http.port and quarkus.http.test-port of the JVM of the
 * tests to this port, and never clear them: the applications started by the next scenarios would listen on the same
 * port, not on a random one. They are restored after each scenario, not after each launch of the application.
 * <p>
 * An integration test class extending a <code>@QuarkusTest</code> class, as the Quarkus project template creates
 * them, is also extended by QuarkusTestExtension. When a test fails, QuarkusTestExtension finds the state of the
 * application started by QuarkusIntegrationTestExtension, created by another testing type: it closes it, which stops
 * the application (AbstractQuarkusTestWithContextExtension.getState, called by markTestAsFailed). Quarkus then
 * launches the application again for the next test of the class. With Quarkus 3.8 to 3.27, this new application
 * listens on the port of the first one: the system properties are restored only after the scenario.
 */
final class IntegrationTestScenarios {

    private static final Set<String> PROPERTIES_SET_BY_QUARKUS
            = new HashSet<>(Arrays.asList("quarkus.http.port", "quarkus.http.test-port", "test.url"));

    private IntegrationTestScenarios() { }

    static ScenarioResult run(Class<?> scenarioClass) {
        return run(scenarioClass, Collections.emptyMap());
    }

    // As with -DdisableQuickPerf=true in the configuration of Failsafe
    static ScenarioResult runWithQuickPerfDisabledBySystemProperty(Class<?> scenarioClass) {
        return run(scenarioClass, Collections.singletonMap("disableQuickPerf", "true"));
    }

    private static ScenarioResult run(Class<?> scenarioClass, Map<String, String> systemProperties) {
        Set<String> propertiesToRestore = new HashSet<>(PROPERTIES_SET_BY_QUARKUS);
        propertiesToRestore.addAll(systemProperties.keySet());
        Map<String, String> previousValues = new HashMap<>();
        for (String property : propertiesToRestore) {
            previousValues.put(property, System.getProperty(property));
        }
        systemProperties.forEach(System::setProperty);
        try {
            return QuarkusScenarios.run(scenarioClass);
        } finally {
            previousValues.forEach(IntegrationTestScenarios::restore);
        }
    }

    private static void restore(String property, String previousValue) {
        if (previousValue == null) {
            System.clearProperty(property);
        } else {
            System.setProperty(property, previousValue);
        }
    }

}
