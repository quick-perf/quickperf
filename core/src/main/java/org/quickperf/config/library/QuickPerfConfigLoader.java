/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.config.library;

import org.quickperf.RecorderExecutionOrder;

import java.util.Collection;

public interface QuickPerfConfigLoader {

    Collection<AnnotationConfig> loadAnnotationConfigs();

    Collection<RecorderExecutionOrder> loadRecorderExecutionOrdersBeforeTestMethod();

    Collection<RecorderExecutionOrder> loadRecorderExecutionOrdersAfterTestMethod();

}
