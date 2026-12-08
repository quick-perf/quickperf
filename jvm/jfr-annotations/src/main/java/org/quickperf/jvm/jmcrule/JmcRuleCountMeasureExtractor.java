/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmcrule;

import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.jvm.jfr.JfrRecording;
import org.quickperf.unit.Count;

import java.util.List;

public class JmcRuleCountMeasureExtractor implements ExtractablePerformanceMeasure<JfrRecording, JmcRulesMeasure> {

    public static final JmcRuleCountMeasureExtractor INSTANCE = new JmcRuleCountMeasureExtractor();

    private JmcRuleCountMeasureExtractor() {
    }

    @Override
    public JmcRulesMeasure extractPerfMeasureFrom(JfrRecording jfrRecording) {
        List<Count> jmcRules = JmcRulesEvaluator.evaluateJmcRulesOn(jfrRecording);
        return new JmcRulesMeasure(jmcRules);
    }

}