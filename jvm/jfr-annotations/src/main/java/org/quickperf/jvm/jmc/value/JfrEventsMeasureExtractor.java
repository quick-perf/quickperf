/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmc.value;

import org.openjdk.jmc.common.item.IItemCollection;
import org.quickperf.ExtractablePerformanceMeasure;
import org.quickperf.jvm.jfr.JfrRecording;
import org.quickperf.measure.PerfMeasure;

public class JfrEventsMeasureExtractor implements ExtractablePerformanceMeasure<JfrRecording, PerfMeasure> {

    public static final JfrEventsMeasureExtractor INSTANCE = new JfrEventsMeasureExtractor();

    private JfrEventsMeasureExtractor() { }

    @Override
    public PerfMeasure extractPerfMeasureFrom(JfrRecording jfrRecording) {
        IItemCollection jfrEvents = jfrRecording.getJfrEvents();
        return new JfrEventsMeasure(jfrEvents);
    }

}
