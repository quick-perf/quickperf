/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.framework.quickperf;

import org.quickperf.sql.framework.ClassPath;
import org.quickperf.sql.framework.QuickPerfSuggestion;

public class DataSourceFrameworkConfigFactory {

    private DataSourceFrameworkConfigFactory() { }

    public static QuickPerfSuggestion makeFrom(ClassPath classPath) {

        if(classPath.containsSpringCore()) {
            return new SpringDataSourceConfig(classPath);
        }
        if(classPath.containsQuarkusCore()) {
            return new QuarkusDataSourceConfig();
        }
        if(classPath.containsMicronautData()) {
            return new MicronautDataConfig();
        }
        if(classPath.containsMicronautHibernateJpa()) {
            return new MicronautHibernateJpaConfig();
        }

        return new DefaultConfig();

    }

}
