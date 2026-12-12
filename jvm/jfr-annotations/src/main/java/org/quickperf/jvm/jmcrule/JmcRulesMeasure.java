/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmcrule;

import org.quickperf.measure.PerfMeasure;
import org.quickperf.unit.Count;

import java.util.List;

public class JmcRulesMeasure implements PerfMeasure<List<Count>, Void>{

    private final List<Count> jmcRules;

    public JmcRulesMeasure(List<Count> jmcRules) {
        this.jmcRules = jmcRules;
    }

    @Override
    public List<Count> getValue() {
        return jmcRules;
    }

    @Override
    public Void getUnit() {
        return null;
    }

    @Override
    public String getComment() {
        return null;
    }

}
