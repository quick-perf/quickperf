/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf;

import org.junit.Test;

import java.lang.annotation.Annotation;

import static org.assertj.core.api.Assertions.assertThat;

public class AnnotationFormatterTest {

    private @interface PerfAnnotation1 {
    }

    private @interface PerfAnnotation2 {

        int param1();

        int param2();

    }

    @Test
    public void
    should_format_annotation() {

        // GIVEN
        AnnotationFormatter annotationFormatter = AnnotationFormatter.INSTANCE;

        PerfAnnotation1 perfAnnotation1 = new PerfAnnotation1() {
            @Override
            public Class<? extends Annotation> annotationType() {
                return PerfAnnotation1.class;
            }
        };

        // WHEN
        String formattedAnnotation = annotationFormatter.format(perfAnnotation1);

        // THEN
        assertThat(formattedAnnotation).isEqualTo("@PerfAnnotation1");

    }

    @Test
    public void
    should_format_annotation_with_parameters() {

        // GIVEN
        AnnotationFormatter annotationFormatter = AnnotationFormatter.INSTANCE;

        PerfAnnotation2 perfAnnotation2 = new PerfAnnotation2() {

            @Override
            public Class<? extends Annotation> annotationType() {
                return PerfAnnotation2.class;
            }

            @Override
            public int param1() {
                return 10;
            }

            @Override
            public int param2() {
                return 20;
            }
        };

        // WHEN
        String formattedAnnotation = annotationFormatter.format(perfAnnotation2);

        // THEN
        assertThat(formattedAnnotation).contains("@PerfAnnotation2(")
                                       .contains("param1=10")
                                       .contains("param2=20")
                                       .contains(")")
                                       ;
    }

}