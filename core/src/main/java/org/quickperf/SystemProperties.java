/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

public class SystemProperties {

    private SystemProperties() {}

    public static final SystemProperty<String> WORKING_FOLDER =
            new SystemProperty<String>() {

                private final String name = "quickPerfWorkingFolder";

                @Override
                public String evaluate() {
                    return System.getProperty(name);
                }

                @Override
                public String buildForJvm(String workingFolderPath) {
                    return "-D" + name + "=" + workingFolderPath;
                }
            };

    public static final SystemProperty<Boolean> TEST_CODE_EXECUTING_IN_NEW_JVM =
            new SystemProperty<Boolean>() {

                private final String name = "quickPerfToExecInASpecificJvm";

                @Override
                public Boolean evaluate() {
                    String booleanAsString = System.getProperty(name);
                    return Boolean.valueOf(booleanAsString);
                }

                @Override
                public String buildForJvm(String propertyValue) {
                    return "-D" + name + "=" + propertyValue;
                }
            };

    public static final SystemProperty<Boolean> QUICK_PERF_DISABLED =
            new SystemProperty<Boolean>() {

                private final String name = "disableQuickPerf";

                @Override
                public Boolean evaluate() {
                    String booleanAsString = System.getProperty(name);
                    return Boolean.valueOf(booleanAsString);
                }

                @Override
                public String buildForJvm(String propertyValue) {
                    return "-D" + name + "=" + propertyValue;
                }
            };

    public static final SystemProperty<Boolean> SIMPLIFIED_SQL_DISPLAY =
            new SystemProperty<Boolean>() {

                private final String name = "limitQuickPerfSqlInfoOnConsole";

                @Override
                public Boolean evaluate() {
                    String booleanAsString = System.getProperty(name);
                    return Boolean.valueOf(booleanAsString);
                }

                @Override
                public String buildForJvm(String propertyValue) {
                    return "-D" + name + "=" + propertyValue;
                }
            };

    public static final SystemProperty<Boolean> SIMPLIFIED_JVM_PROFILE_DISPLAY =
            new SystemProperty<Boolean>() {

                private final String name = "limitQuickPerfJvmInfoOnConsole";

                @Override
                public Boolean evaluate() {
                    String booleanAsString = System.getProperty(name);
                    return Boolean.valueOf(booleanAsString);
                }

                @Override
                public String buildForJvm(String propertyValue) {
                    return "-D" + name + "=" + propertyValue;
                }
            };
}
