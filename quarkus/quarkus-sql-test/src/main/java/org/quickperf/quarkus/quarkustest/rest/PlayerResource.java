/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.quickperf.quarkus.quarkustest.service.PlayerService;

// A blocking endpoint: Quarkus executes it on a worker thread, not on the test thread
@Path("/players")
public class PlayerResource {

    @Inject
    PlayerService playerService;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String players() {
        return String.join(",", playerService.findPlayersWithTeamName());
    }

}
