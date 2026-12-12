/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.perfrecording.PerfRecorderParameters;

public class AnnotationProfilingParameters implements PerfRecorderParameters {

    private final boolean beforeAndAfterTestMethodExecution;

    private final ProfilingParameters profilingParameters;

    public AnnotationProfilingParameters( ProfilingParameters profilingParameters
                                        , boolean profileBeforeAndTestMethodExecution) {
        this.profilingParameters = profilingParameters;
        this.beforeAndAfterTestMethodExecution = profileBeforeAndTestMethodExecution;

    }

    public boolean isBeforeAndAfterTestMethodExecution() {
        return beforeAndAfterTestMethodExecution;
    }

    public ProfilingParameters getProfilingParameters() {
        return profilingParameters;
    }

}
