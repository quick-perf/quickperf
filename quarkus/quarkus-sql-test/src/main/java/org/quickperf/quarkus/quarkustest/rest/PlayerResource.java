/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.rest;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.context.ManagedExecutor;
import org.quickperf.quarkus.quarkustest.service.PlayerService;

import java.util.stream.LongStream;

// A blocking endpoint: Quarkus executes it on a worker thread, not on the test thread
@Path("/players")
public class PlayerResource {

    @Inject
    PlayerService playerService;

    @Inject
    ManagedExecutor managedExecutor;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String players() {
        return String.join(",", playerService.findPlayersWithTeamName());
    }

    // One transaction for each player
    @POST
    @Path("/{firstId}/{numberOfPlayers}")
    public void addPlayers(@PathParam("firstId") long firstId, @PathParam("numberOfPlayers") int numberOfPlayers) {
        for (long id = firstId; id < firstId + numberOfPlayers; id++) {
            playerService.addPlayer(id);
        }
    }

    // One task and one transaction for each player
    @POST
    @Path("/{firstId}/{numberOfPlayers}/in-tasks")
    public void addPlayersInTasks(@PathParam("firstId") long firstId, @PathParam("numberOfPlayers") int numberOfPlayers) {
        LongStream.range(firstId, firstId + numberOfPlayers)
                  .forEach(id -> managedExecutor.runAsync(() -> playerService.addPlayer(id)).join());
    }

}
