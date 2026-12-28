/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import org.quickperf.sql.execution.SqlAnalysis;
import org.quickperf.writer.DefaultWriterFactory;
import org.quickperf.writer.WriterFactory;

import java.lang.annotation.Annotation;

/**
 * <p>This class helps to build SQL annotations with a global scope.</p>
 *
 *@see <a href="https://github.com/quick-perf/doc/wiki/QuickPerf#annotation-scopes"><i>QuickPerf annotations
 *scopes</i></a>
 *@see org.quickperf.config.SpecifiableGlobalAnnotations
 */
public class SqlAnnotationBuilder {

    private SqlAnnotationBuilder() {}

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisableLikeWithLeadingWildcard} annotation.
     *
     * @return the built annotation
     */
    public static DisableLikeWithLeadingWildcard disableLikeWithLeadingWildcard() {
        return new DisableLikeWithLeadingWildcard() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableLikeWithLeadingWildcard.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoNPlusOneSelects} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoNPlusOneSelects expectNoNPlusOneSelects() {
        return expectNoNPlusOneSelects(2);
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoNPlusOneSelects} annotation.
     *
     * @param ignoredTables the names of the tables to ignore, in addition to the ones of the Spring Batch metadata
     * @return the built annotation
     */
    public static ExpectNoNPlusOneSelects expectNoNPlusOneSelects(final String... ignoredTables) {
        return expectNoNPlusOneSelects(2, ignoredTables);
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoNPlusOneSelects} annotation.
     *
     * @param threshold the number of different parameter values from which the same SELECT statement makes the test
     *                  fail, at least 2
     * @param ignoredTables the names of the tables to ignore, in addition to the ones of the Spring Batch metadata
     * @return the built annotation
     */
    public static ExpectNoNPlusOneSelects expectNoNPlusOneSelects(final int threshold, final String... ignoredTables) {
        return new ExpectNoNPlusOneSelects() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoNPlusOneSelects.class;
            }
            @Override
            public int threshold() {
                return threshold;
            }
            @Override
            public String[] ignoredTables() {
                return ignoredTables.clone();
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisableSameSelectTypesWithDifferentParamValues} annotation.
     *
     * @return the built annotation
     * @deprecated Use {@link #expectNoNPlusOneSelects()} instead.
     */
    @Deprecated
    public static DisableSameSelectTypesWithDifferentParamValues disableSameSelectTypesWithDifferentParamValues() {
        return new DisableSameSelectTypesWithDifferentParamValues() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableSameSelectTypesWithDifferentParamValues.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoDuplicateSelects} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoDuplicateSelects expectNoDuplicateSelects() {
        return new ExpectNoDuplicateSelects() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoDuplicateSelects.class;
            }
        };
    }

    /**
     *Allows to build {@link DisableSameSelects} annotation.
     *
     * @return the built annotation
     * @deprecated Use {@link #expectNoDuplicateSelects()} instead.
     */
    @Deprecated
    public static DisableSameSelects disableSameSelects() {
        return new DisableSameSelects() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableSameSelects.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoStatements} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoStatements expectNoStatements() {
        return new ExpectNoStatements() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoStatements.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisableStatements} annotation.
     *
     * @return the built annotation
     * @deprecated Use {@link #expectNoStatements()} instead.
     */
    @Deprecated
    public static DisableStatements disableStatements() {
        return new DisableStatements() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableStatements.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoInlinedParameters} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoInlinedParameters expectNoInlinedParameters() {
        return new ExpectNoInlinedParameters() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoInlinedParameters.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisableQueriesWithoutBindParameters} annotation.
     *
     * @return the built annotation
     * @deprecated Use {@link #expectNoInlinedParameters()} instead.
     */
    @Deprecated
    public static DisableQueriesWithoutBindParameters disableQueriesWithoutBindParameters() {
        return new DisableQueriesWithoutBindParameters() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisableQueriesWithoutBindParameters.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectJdbcBatching} annotation.
     *
     * @return the built annotation
     */
    public static ExpectJdbcBatching expectJdbcBatching() {
        return expectJdbcBatching(-1, new String[0]);
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectJdbcBatching} annotation.
     *
     * @param batchSize the expected batch size, zero meaning that JDBC batching is disabled
     * @return the built annotation
     */
    public static ExpectJdbcBatching expectJdbcBatching(final int batchSize) {
        return expectJdbcBatching(batchSize, new String[0]);
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectJdbcBatching} annotation.
     *
     * @param ignoredTables the names of the tables to ignore, in addition to the ones of the Spring Batch metadata and of
     *                      the next ids of Hibernate
     * @return the built annotation
     * @see ExpectJdbcBatching#ignoredTables()
     */
    public static ExpectJdbcBatching expectJdbcBatching(final String... ignoredTables) {
        return expectJdbcBatching(-1, ignoredTables);
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectJdbcBatching} annotation.
     *
     * @param batchSize the expected batch size, zero meaning that JDBC batching is disabled
     * @param ignoredTables the names of the tables to ignore, in addition to the ones of the Spring Batch metadata and of
     *                      the next ids of Hibernate
     * @return the built annotation
     * @see ExpectJdbcBatching#ignoredTables()
     */
    public static ExpectJdbcBatching expectJdbcBatching(final int batchSize, final String... ignoredTables) {
        return new ExpectJdbcBatching() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectJdbcBatching.class;
            }
            @Override
            public int batchSize() {
                return batchSize;
            }
            @Override
            public String[] ignoredTables() {
                return ignoredTables.clone();
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectJdbcQueryExecution} annotation.
     *
     * @param value the expected number of JDBC query executions
     * @return the built annotation
     */
    public static ExpectJdbcQueryExecution expectJdbcQueryExecution(final int value) {
        return new ExpectJdbcQueryExecution() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectJdbcQueryExecution.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxJdbcQueryExecution} annotation.
     *
     * @param value the maximum number of JDBC query executions
     * @return the built annotation
     */
    public static ExpectMaxJdbcQueryExecution expectMaxJdbcQueryExecution(final int value) {
        return new ExpectMaxJdbcQueryExecution() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxJdbcQueryExecution.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxSelectedColumn} annotation.
     *
     * @param value the maximum number of selected columns
     * @return the built annotation
     */
    public static ExpectMaxSelectedColumn expectMaxSelectedColumn(final int value) {
        return new ExpectMaxSelectedColumn() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxSelectedColumn.class;
            }
            @Override

            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectSelectedColumn} annotation.
     *
     * @param value the expected number of selected columns
     * @return the built annotation
     */
    public static ExpectSelectedColumn expectSelectedColumn(final int value) {
        return new ExpectSelectedColumn() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectSelectedColumn.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxInsert} annotation.
     *
     * @param value the maximum number of insert statements
     * @return the built annotation
     */
    public static ExpectMaxInsert expectMaxInsert(final int value) {
        return new ExpectMaxInsert() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxInsert.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxSelect} annotation.
     *
     * @param value the maximum number of select statements
     * @return the built annotation
     */
    public static ExpectMaxSelect expectMaxSelect(final int value) {
        return new ExpectMaxSelect() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxSelect.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectDelete} annotation.
     *
     * @param value the expected number of delete statements
     * @return the built annotation
     */
    public static ExpectDelete expectDelete(final int value) {
        return new ExpectDelete() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectDelete.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectInsert} annotation.
     *
     * @param value the expected number of insert statements
     * @return the built annotation
     */
    public static ExpectInsert expectInsert(final int value) {
        return new ExpectInsert() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectInsert.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectSelect} annotation.
     *
     * @param value the expected number of select statements
     * @return the built annotation
     */
    public static ExpectSelect expectSelect(final int value) {
        return new ExpectSelect() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectSelect.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectUpdate} annotation.
     *
     * @param value the expected number of update statements
     * @return the built annotation
     */
    public static ExpectUpdate expectUpdate(final int value) {
        return new ExpectUpdate() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectUpdate.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxUpdate} annotation.
     *
     * @param value the maximum number of update statements
     * @return the built annotation
     */
    public static ExpectMaxUpdate expectMaxUpdate(final int value) {
        return new ExpectMaxUpdate() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxUpdate.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxUpdatedColumn} annotation.
     *
     * @param value the maximum number of updated columns
     * @return the built annotation
     */
    public static ExpectMaxUpdatedColumn expectMaxUpdatedColumn(final int value) {
        return new ExpectMaxUpdatedColumn() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxUpdatedColumn.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxQueryExecutionTime} annotation.
     *
     * @param thresholdInMilliSeconds the maximum execution time of a query in milliseconds
     * @return the built annotation
     */
    public static ExpectMaxQueryExecutionTime expectMaxQueryExecutionTime(final int thresholdInMilliSeconds) {
        return new ExpectMaxQueryExecutionTime() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxQueryExecutionTime.class;
            }

            @Override
            public int thresholdInMilliSeconds() {
                return thresholdInMilliSeconds;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisplaySql} annotation.
     *
     * @return the built annotation
     */
    public static DisplaySql displaySql() {
        return new DisplaySql() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisplaySql.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.DisplaySqlOfTestMethodBody} annotation.
     *
     * @return the built annotation
     */
    public static DisplaySqlOfTestMethodBody displaySqlOfTestMethodBody() {
        return new DisplaySqlOfTestMethodBody() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return DisplaySqlOfTestMethodBody.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectUpdatedColumn} annotation.
     *
     * @param value the expected number of updated columns
     * @return the built annotation
     */
    public static ExpectUpdatedColumn expectUpdatedColumn(final int value) {
        return new ExpectUpdatedColumn() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectUpdatedColumn.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectMaxDelete} annotation.
     *
     * @param value the maximum number of delete statements
     * @return the built annotation
     */
    public static ExpectMaxDelete expectMaxDelete(final int value) {
        return new ExpectMaxDelete() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectMaxDelete.class;
            }
            @Override
            public int value() {
                return value;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectNoConnectionLeak} annotation.
     *
     * @return the built annotation
     */
    public static ExpectNoConnectionLeak expectNoConnectionLeak() {
        return new ExpectNoConnectionLeak() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectNoConnectionLeak.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.ExpectAllConnectionsUsed} annotation.
     *
     * @return the built annotation
     */
    public static ExpectAllConnectionsUsed expectAllConnectionsUsed() {
        return new ExpectAllConnectionsUsed() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return ExpectAllConnectionsUsed.class;
            }
        };
    }

    /**
     *Allows to build {@link org.quickperf.sql.annotation.AnalyzeSql} annotation.
     *
     * @param writerFactoryClass the class building the writer of the SQL report, for example
     *                           {@link DefaultWriterFactory} to display the report in the console
     * @return the built annotation
     */
    public static AnalyzeSql analyzeSql(final Class<? extends WriterFactory> writerFactoryClass) {
        return new AnalyzeSql() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return AnalyzeSql.class;
            }
            @Override
            public Class<? extends WriterFactory> writerFactory() {
                return writerFactoryClass;
            }
        };
    }

}
