/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.measure;

public class BooleanMeasure extends AbstractComparablePerfMeasure<BooleanMeasure> {

    public static final BooleanMeasure TRUE = new BooleanMeasure(true);

    public static final BooleanMeasure FALSE = new BooleanMeasure(false);

    private static final String NO_COMMENT = "";

    private final Boolean value;

    private final String comment;

    public static BooleanMeasure of(boolean value) {
        return value ? BooleanMeasure.TRUE : BooleanMeasure.FALSE;
    }

    public BooleanMeasure(Boolean value) {
        this.value = value;
        this.comment = NO_COMMENT;
    }

    @Override
    public Boolean getValue() {
        return value;
    }

    public boolean isTrue() {
        return this == TRUE || value.equals(Boolean.TRUE);
    }

    @Override
    public Void getUnit() {
        return null;
    }

    @Override
    public String getComment() {
        return comment;
    }

    @Override
    public int compareTo(BooleanMeasure otherBooleanMeasure) {
        return this.getValue().compareTo(otherBooleanMeasure.getValue());
    }

}
