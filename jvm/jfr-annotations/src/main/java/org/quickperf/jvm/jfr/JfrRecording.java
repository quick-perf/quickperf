/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.jfr;

import org.openjdk.jmc.common.item.IItemCollection;
import org.quickperf.perfrecording.PerfRecord;

public class JfrRecording implements PerfRecord {

    private final IItemCollection jfrEvents;

    public JfrRecording(IItemCollection jfrEvents) {
        this.jfrEvents = jfrEvents;
    }

    public IItemCollection getJfrEvents() {
        return jfrEvents;
    }

}
