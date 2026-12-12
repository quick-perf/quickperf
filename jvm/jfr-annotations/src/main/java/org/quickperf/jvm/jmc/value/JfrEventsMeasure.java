/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jmc.value;

import org.openjdk.jmc.common.item.IItemCollection;
import org.quickperf.measure.PerfMeasure;
import org.quickperf.unit.NoUnit;

public class JfrEventsMeasure implements PerfMeasure<IItemCollection, NoUnit> {

    private final IItemCollection jfrEvents;

    public JfrEventsMeasure(IItemCollection jfrEvents) {
        this.jfrEvents = jfrEvents;
    }

    @Override
    public IItemCollection getValue() {
        return jfrEvents;
    }

    @Override
    public NoUnit getUnit() {
        return NoUnit.INSTANCE;
    }

    @Override
    public String getComment() {
        return "";
    }

}
