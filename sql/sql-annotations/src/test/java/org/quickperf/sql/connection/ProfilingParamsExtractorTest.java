/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection;

import org.assertj.core.api.ThrowableAssert;
import org.junit.Test;
import org.quickperf.sql.annotation.ProfileConnection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

public class ProfilingParamsExtractorTest {

    @ProfileConnection(displayStackTrace = true, stackDepth = -2)
    private static class ProfileConnectionWithStackDepthLowerThanMinusOne { }

    @Test public void
    should_throw_an_illegal_argument_exception_if_the_stack_depth_is_lower_than_minus_one() {

        // GIVEN
        final ProfileConnection profileConnection =
                ProfileConnectionWithStackDepthLowerThanMinusOne.class.getAnnotation(ProfileConnection.class);
        final ProfilingParamsExtractor profilingParamsExtractor = new ProfilingParamsExtractor();

        // WHEN
        Throwable throwable = catchThrowable(new ThrowableAssert.ThrowingCallable() {
            @Override
            public void call() {
                profilingParamsExtractor.extractFrom(profileConnection);
            }
        });

        // THEN
        assertThat(throwable).isInstanceOf(IllegalArgumentException.class)
                             .hasMessage("The stackDepth of @ProfileConnection should be a positive value"
                                       + " or -1 to display at most 1000 elements, but it is -2.");

    }

}
