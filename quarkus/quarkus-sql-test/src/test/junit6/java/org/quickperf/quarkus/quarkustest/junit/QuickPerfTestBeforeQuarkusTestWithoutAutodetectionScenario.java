/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.junit;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.quickperf.junit6.QuickPerfTest;
import org.quickperf.quarkus.quarkustest.service.PlayerService;
import org.quickperf.sql.annotation.ExpectSelect;

import static org.assertj.core.api.Assertions.assertThat;

// A scenario of QuickPerfTestWithoutAutodetectionTest, which executes it without the autodetection of the JUnit
// extensions: @QuickPerfTest registers QuickPerf before QuarkusTestExtension. A top-level class, which continuous
// testing does not execute (see continuous-testing.sh), with a name that neither Surefire nor Failsafe selects
@QuickPerfTest
@QuarkusTest
public class QuickPerfTestBeforeQuarkusTestWithoutAutodetectionScenario {

    @Inject
    PlayerService playerService;

    @ExpectSelect(2)
    @Test
    public void execute_two_selects_expecting_two() {
        assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
    }

    @ExpectSelect(1)
    @Test
    public void execute_two_selects_expecting_one() {
        assertThat(playerService.findPlayersWithTeamName()).hasSize(2);
    }

}
