/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import java.util.Arrays;
import java.util.List;

/**
 * The parameter values of a statement execution. The arrays are compared by content: a <code>UUID</code> can be bound as
 * an array of bytes for example, with a new array for each execution.
 */
class ParamValues {

    private final Object[] values;

    ParamValues(List<Object> values) {
        this.values = values.toArray();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ParamValues
            && Arrays.deepEquals(values, ((ParamValues) other).values);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(values);
    }

}
