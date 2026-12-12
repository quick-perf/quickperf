/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.unit;

import org.quickperf.measure.AbstractComparablePerfMeasure;

public class Count extends AbstractComparablePerfMeasure<Count> {

    public static final Count ZERO = new Count(0);

    public static final Count ONE = new Count(1);

    private static final String NO_COMMENT = "";

    private final Long value;

    private final CountUnit unit;

    private final String comment;

    public Count(Integer value) {
        this.value = value.longValue();
        this.unit = CountUnit.COUNT;
        this.comment = NO_COMMENT;
    }

    public Count(Long value, String comment) {
        this.value = value;
        this.unit = CountUnit.COUNT;
        this.comment = comment;
    }

    public Count(Long value) {
        this.value = value;
        this.unit = CountUnit.COUNT;
        this.comment = NO_COMMENT;
    }

    @Override
    public Long getValue() {
        return value;
    }

    @Override
    public CountUnit getUnit() {
        return unit;
    }

    @Override
    public String getComment() {
        return comment;
    }

    @Override
    public int compareTo(Count otherCount) {
        return this.getValue().compareTo(otherCount.getValue());
    }

}