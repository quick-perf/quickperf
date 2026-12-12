/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.QuickPerfSuggestion;

public class MicronautHibernateJpaConfig implements QuickPerfSuggestion {

    @Override
    public String getMessage() {
        return "Project example with QuickPerf: " + "https://github.com/quick-perf/quickperf-examples/tree/master/micronaut-hibernate-jpa";
    }

}
