/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.testngspringboottest.dto;

import java.io.Serializable;

public record PlayerWithTeamName(String firstName, String lastName, String team) implements Serializable {
}
