/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.measure;

import org.quickperf.perfrecording.PerfRecord;

public interface PerfMeasure<V, U> extends PerfRecord {

    PerfMeasure NONE = new PerfMeasure() {

        final Object value = new Object();

        final Object unit = new Object();

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public Object getUnit() {
            return unit;
        }

        @Override
        public String getComment() {
            return "";
        }

        @Override
        public boolean equals(Object obj) {
            return obj == NONE;
        }

        @Override
        public String toString() {
            return "No perf measure.";
        }

    };

    V getValue();

    U getUnit();

    String getComment();

}
