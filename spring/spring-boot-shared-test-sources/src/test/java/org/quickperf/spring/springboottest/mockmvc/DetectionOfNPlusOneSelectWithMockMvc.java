/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.springboottest.mockmvc;

import org.junit.jupiter.api.Test;
import org.quickperf.junit5.QuickPerfTest;
import org.quickperf.spring.springboottest.FootballApplication;
import org.quickperf.spring.springboottest.SpringBootGeneration;
import org.quickperf.sql.annotation.ExpectSelect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@QuickPerfTest
@SpringBootTest(classes = {FootballApplication.class})
@SpringBootGeneration.AutoConfigureMockMvc
public class DetectionOfNPlusOneSelectWithMockMvc {

    @Autowired
    private MockMvc mockMvc;

    @ExpectSelect(1)
    @Test
    void should_find_all_players() throws Exception {
        mockMvc.perform(get("/players"))
               .andExpect(status().isOk());
    }

}
