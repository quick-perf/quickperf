/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.config.library;

import org.quickperf.perfrecording.ExecutionOrderOfPerfRecorders;

public class QuickPerfConfigs {

    private final SetOfAnnotationConfigs testAnnotationConfigs;

    private final ExecutionOrderOfPerfRecorders executionOrderOfPerfRecorders;

    public QuickPerfConfigs( SetOfAnnotationConfigs testAnnotationConfigs
                           , ExecutionOrderOfPerfRecorders executionOrderOfPerfRecorders
    ) {
        this.executionOrderOfPerfRecorders = executionOrderOfPerfRecorders;
        this.testAnnotationConfigs = testAnnotationConfigs;
    }

    public SetOfAnnotationConfigs getTestAnnotationConfigs() {
        return testAnnotationConfigs;
    }

    public ExecutionOrderOfPerfRecorders getExecutionOrderOfPerfRecorders() {
        return executionOrderOfPerfRecorders;
    }

}
