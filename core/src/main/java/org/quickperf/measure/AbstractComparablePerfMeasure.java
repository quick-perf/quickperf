/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.measure;

public abstract class AbstractComparablePerfMeasure<M extends PerfMeasure> implements PerfMeasure, Comparable<M> {

    public boolean isEqualTo(M otherMeasure) {
        return this.compareTo(otherMeasure) == 0;
    }

    public boolean isLessThan(M otherMeasure) {
        return this.compareTo(otherMeasure) < 0;
    }

    public boolean isGreaterThan(M otherMeasure) {
        return this.compareTo(otherMeasure) > 0;
    }

}
