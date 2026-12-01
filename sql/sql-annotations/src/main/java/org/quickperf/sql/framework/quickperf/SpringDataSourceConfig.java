/*
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with
 * the License. You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on
 * an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations under the License.
 *
 * Copyright 2019-2022 the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.QuickPerfSuggestion;

import static org.quickperf.sql.framework.quickperf.QuickPerfDependency.*;

class SpringDataSourceConfig implements QuickPerfSuggestion {

    private static final String LINE_SEPARATOR = System.lineSeparator();

    private final ClassPath classPath;

    SpringDataSourceConfig(ClassPath classPath) {
        this.classPath = classPath;
    }

    @Override
    public String getMessage() {

        if (classPath.containsSpringBoot1()) {
            if (classPath.contains(QUICKPERF_SPRING_BOOT_1_SQL_STARTER)) {
                // The starter configures the proxy
                return "";
            }
            return "To configure it, add the following dependency: "
                  + LINE_SEPARATOR + format(QUICKPERF_SPRING_BOOT_1_SQL_STARTER);
        }

        // Spring Boot 2 runs on Spring 5. On its class path, a library jar such as jasypt-spring-boot-3.0.4.jar also
        // matches spring-boot-3
        if ((classPath.containsSpringBoot3() || classPath.containsSpringBoot4()) && !classPath.containsSpring5()) {
            if (classPath.contains(QUICKPERF_SQL_SPRING_BOOT_STARTER)) {
                // The starter configures the proxy
                return "";
            }
            if (classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)) {
                // Spring Boot 3 ignores the auto-configurations of spring.factories: the starter registers nothing
                return    QUICKPERF_SPRING_BOOT_2_SQL_STARTER.getArtifactId() + " supports Spring Boot 2 only."
                        + " Replace it with: "
                        + LINE_SEPARATOR + format(QUICKPERF_SQL_SPRING_BOOT_STARTER);
            }
            return   "To configure it, add the following dependency: "
                    + LINE_SEPARATOR + format(QUICKPERF_SQL_SPRING_BOOT_STARTER);
        }

        if (classPath.containsSpringBoot2()) {
            if (classPath.contains(QUICKPERF_SPRING_BOOT_2_SQL_STARTER)) {
                // The starter configures the proxy
                return "";
            }
            return   "To configure it, add the following dependency: "
                    + LINE_SEPARATOR + format(QUICKPERF_SPRING_BOOT_2_SQL_STARTER);
        }

        if (classPath.containsSpring4()) {
            if (classPath.contains(QUICKPERF_SQL_SPRING_4)) {
                return    "Add QuickPerfSqlConfig to the configuration classes of the test:"
                        + LINE_SEPARATOR + buildQuickPerfSqlConfigExample()
                        + LINE_SEPARATOR;
            }
            return   "To configure the proxy, add the following dependency: "
                    + LINE_SEPARATOR + format(QUICKPERF_SQL_SPRING_4)
                    + LINE_SEPARATOR + "Then add QuickPerfSqlConfig to the configuration classes of the test:"
                    + LINE_SEPARATOR + buildQuickPerfSqlConfigExample();
        }

        // quick-perf-sql-spring5 runs on Spring 6 and 7: the starter relies on it for Boot 3 and Boot 4
        if (classPath.containsSpring5() || classPath.containsSpring6() || classPath.containsSpring7()) {
            if (classPath.contains(QUICKPERF_SQL_SPRING_5)) {
                return    "Add QuickPerfSqlConfig to the configuration classes of the test:"
                        + LINE_SEPARATOR + buildQuickPerfSqlConfigExample()
                        + LINE_SEPARATOR;
            }
            return  "To configure the proxy, add the following dependency: "
                    + LINE_SEPARATOR + format(QUICKPERF_SQL_SPRING_5)
                    + LINE_SEPARATOR + "Then add QuickPerfSqlConfig to the configuration classes of the test:"
                    + LINE_SEPARATOR + buildQuickPerfSqlConfigExample();
        }

        return "";

    }

    // Without Spring Boot, the Spring TestContext Framework ignores @Import on a test class
    private String buildQuickPerfSqlConfigExample() {
        return                     "\timport org.quickperf.spring.sql.QuickPerfSqlConfig;"
                + LINE_SEPARATOR + "\t..."
                + LINE_SEPARATOR + "\t@ContextConfiguration(classes = {YourConfig.class, QuickPerfSqlConfig.class})"
                + LINE_SEPARATOR + "\tpublic class TestClass {"
                + LINE_SEPARATOR + "You can also put @Import(QuickPerfSqlConfig.class) on YourConfig, or on another @Configuration"
                + " class of the test. Without Spring Boot, @Import on the test class has no effect.";
    }


    public String format(QuickPerfDependency quickPerfDependency) {
        return    "\t* Maven"
                + LINE_SEPARATOR
                + quickPerfDependency.toMavenWithVersion()
                + LINE_SEPARATOR
                + "\t* Gradle"
                + LINE_SEPARATOR
                + quickPerfDependency.toGradleWithVersion()
                + LINE_SEPARATOR
                + "\t* Other: " + quickPerfDependency.getMavenSearchLink()
                ;
    }

}