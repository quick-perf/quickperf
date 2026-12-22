/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.annotation;

import org.junit.Test;
import org.quickperf.writer.DefaultWriterFactory;
import org.quickperf.writer.WriterFactory;

import java.io.StringWriter;
import java.io.Writer;

import static org.assertj.core.api.Assertions.assertThat;

public class SqlAnnotationBuilderTest {

    @Test public void
    should_build_an_analyze_sql_annotation_with_the_default_writer_factory() {

        // WHEN
        AnalyzeSql analyzeSql = SqlAnnotationBuilder.analyzeSql(DefaultWriterFactory.class);

        // THEN
        assertThat(analyzeSql.annotationType()).isEqualTo(AnalyzeSql.class);
        assertThat(analyzeSql.writerFactory()).isEqualTo(DefaultWriterFactory.class);

    }

    @Test public void
    should_build_an_analyze_sql_annotation_with_a_custom_writer_factory() {

        // WHEN
        AnalyzeSql analyzeSql = SqlAnnotationBuilder.analyzeSql(StringWriterFactory.class);

        // THEN
        assertThat(analyzeSql.annotationType()).isEqualTo(AnalyzeSql.class);
        assertThat(analyzeSql.writerFactory()).isEqualTo(StringWriterFactory.class);

    }

    @Test public void
    should_build_an_expect_no_n_plus_one_selects_annotation_with_the_default_threshold() throws NoSuchMethodException {

        // WHEN
        ExpectNoNPlusOneSelects expectNoNPlusOneSelects = SqlAnnotationBuilder.expectNoNPlusOneSelects();

        // THEN
        assertThat(expectNoNPlusOneSelects.annotationType()).isEqualTo(ExpectNoNPlusOneSelects.class);
        Object defaultThreshold = ExpectNoNPlusOneSelects.class.getMethod("threshold").getDefaultValue();
        assertThat(expectNoNPlusOneSelects.threshold()).isEqualTo(defaultThreshold);
        assertThat(expectNoNPlusOneSelects.ignoredTables()).isEmpty();

    }

    @Test public void
    should_build_an_expect_no_n_plus_one_selects_annotation_with_a_threshold() {

        // WHEN
        ExpectNoNPlusOneSelects expectNoNPlusOneSelects = SqlAnnotationBuilder.expectNoNPlusOneSelects(3);

        // THEN
        assertThat(expectNoNPlusOneSelects.annotationType()).isEqualTo(ExpectNoNPlusOneSelects.class);
        assertThat(expectNoNPlusOneSelects.threshold()).isEqualTo(3);
        assertThat(expectNoNPlusOneSelects.ignoredTables()).isEmpty();

    }

    @Test public void
    should_build_an_expect_no_n_plus_one_selects_annotation_with_ignored_tables() {

        // WHEN
        ExpectNoNPlusOneSelects expectNoNPlusOneSelects =
                SqlAnnotationBuilder.expectNoNPlusOneSelects("SETTINGS", "QRTZ_TRIGGERS");

        // THEN
        assertThat(expectNoNPlusOneSelects.threshold()).isEqualTo(2);
        assertThat(expectNoNPlusOneSelects.ignoredTables()).containsExactly("SETTINGS", "QRTZ_TRIGGERS");

    }

    @Test public void
    should_build_an_expect_no_n_plus_one_selects_annotation_with_a_threshold_and_ignored_tables() {

        // WHEN
        ExpectNoNPlusOneSelects expectNoNPlusOneSelects =
                SqlAnnotationBuilder.expectNoNPlusOneSelects(3, "SETTINGS", "QRTZ_TRIGGERS");

        // THEN
        assertThat(expectNoNPlusOneSelects.threshold()).isEqualTo(3);
        assertThat(expectNoNPlusOneSelects.ignoredTables()).containsExactly("SETTINGS", "QRTZ_TRIGGERS");

    }

    public static class StringWriterFactory implements WriterFactory {

        @Override
        public Writer buildWriter() {
            return new StringWriter();
        }

    }

}
