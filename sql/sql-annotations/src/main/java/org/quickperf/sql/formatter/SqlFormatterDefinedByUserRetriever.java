/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.formatter;

import org.quickperf.QuickPerfUserConfigClasses;
import org.quickperf.SystemProperties;
import org.quickperf.sql.SqlFormatter;
import org.quickperf.sql.config.SpecifiableSqlFormatter;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

class SqlFormatterDefinedByUserRetriever {

    static final SqlFormatterDefinedByUserRetriever INSTANCE = new SqlFormatterDefinedByUserRetriever();

    private SqlFormatterDefinedByUserRetriever() {}

    SqlFormatter retrieveSqlFormatterDefinedByUser() {
        SpecifiableSqlFormatter sqlFormatterImpl = null;
        try {
            sqlFormatterImpl = SqlFormatterDefinedByUserRetriever.INSTANCE.findClassImplementingSpecifiableSqlFormatter();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (sqlFormatterImpl != null) {
            return sqlFormatterImpl.specifySqlFormatter();
        }
        return SqlFormatter.NONE;
    }

    private SpecifiableSqlFormatter findClassImplementingSpecifiableSqlFormatter() throws ClassNotFoundException, IOException, InstantiationException, IllegalAccessException {

        QuickPerfUserConfigClasses quickPerfUserConfigClasses = QuickPerfUserConfigClasses.INSTANCE;

        Class[] classes = quickPerfUserConfigClasses.findClasses();
        for (Class clazz : classes) {
            Class[] interfaces = clazz.getInterfaces();
            for (Class interfaceClass : interfaces) {
                if (isSpecifiableSqlFormatterImpl(interfaceClass)) {
                    if (!SystemProperties.TEST_CODE_EXECUTING_IN_NEW_JVM.evaluate()) {
                        System.out.println("A class specifying a SQL basicFormatter has been found: " + clazz.getCanonicalName());
                    }
                    try {
                        return instantiateSpecifiableSqlFormatter(clazz);
                    } catch (InvocationTargetException | NoSuchMethodException e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return null;

    }

    @SuppressWarnings("unchecked")
    private SpecifiableSqlFormatter instantiateSpecifiableSqlFormatter(Class clazz) throws InstantiationException, IllegalAccessException, InvocationTargetException, NoSuchMethodException {
        return (SpecifiableSqlFormatter) clazz.getDeclaredConstructor()
                                         .newInstance();
    }

    private boolean isSpecifiableSqlFormatterImpl(Class interfaceClass) {
        return interfaceClass.getCanonicalName().equals(SpecifiableSqlFormatter.class.getCanonicalName());
    }

}
