/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr.profiler;

public interface JvmProfiler {

    JvmProfiler NONE = new JvmProfiler() {
        @Override
        public void startProfiling(String workingFolderPath) {}

        @Override
        public void stopProfiling(String workingFolderPath) { }
    };

    void startProfiling(String workingFolderPath);

    void stopProfiling(String workingFolderPath);

}
