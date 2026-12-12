/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest.mockmvc;

import org.quickperf.spring.testngspringboottest.FootballApplication;
import org.quickperf.sql.annotation.ExpectSelect;
import org.quickperf.testng.QuickPerfSqlTestNGListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = {FootballApplication.class})
@AutoConfigureMockMvc
@Listeners(QuickPerfSqlTestNGListener.class)
public class DetectionOfNPlusOneSelectWithMockMvc extends AbstractTestNGSpringContextTests {

    @Autowired
    private MockMvc mockMvc;

    @ExpectSelect(1)
    @Test
    public void should_find_all_players() throws Exception {
        mockMvc.perform(get("/players"))
               .andExpect(status().isOk());
    }

}
