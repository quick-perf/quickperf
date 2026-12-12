/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import java.io.IOException;
import java.nio.file.Files;

public class WorkingFolder {

    private static final WorkingFolder NONE = new WorkingFolder("");

    private final String path;

    private WorkingFolder(String path) {
        this.path = path;
    }

    public static WorkingFolder createOrRetrieveWorkingFolder(boolean hasTestMethodToBeLaunchedInASpecificJvm) {

        if (SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
            String path = SystemProperties.WORKING_FOLDER.evaluate();
            return new WorkingFolder(path);
        }

        if (hasTestMethodToBeLaunchedInASpecificJvm) {
            String path = createTempDirectory();
            return new WorkingFolder(path);
        }

        return NONE;

    }

    private static String createTempDirectory() {
        try {
            return Files.createTempDirectory("QuickPerf-").toString();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public String getPath() {
        return path;
    }

}
