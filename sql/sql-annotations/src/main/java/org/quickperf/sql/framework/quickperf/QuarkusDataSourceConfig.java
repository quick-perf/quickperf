/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.QuickPerfSuggestion;

class QuarkusDataSourceConfig implements QuickPerfSuggestion {

    @Override
    public String getMessage() {
        return "Quarkus/QuickPerf project example: https://github.com/quick-perf/quickperf-examples/tree/master/quarkus";
    }

}
