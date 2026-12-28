/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.quickperf.measure.PerfMeasure;

/**
 * Tells if a connection was obtained but not used, and if it was committed or rolled back, as in a transaction.
 */
public enum UnusedConnection implements PerfMeasure<Boolean, Void> {

    NONE, OF_A_TRANSACTION, OTHER;

    @Override
    public Boolean getValue() {
        return this != NONE;
    }

    @Override
    public Void getUnit() {
        return null;
    }

    @Override
    public String getComment() {
        return "";
    }

}
