/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.sqlannotation;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

// A blocking endpoint executing an N+1 select: Quarkus executes it on a worker thread, not on the test thread
@Path(NPlusOneSelectResource.PATH)
public class NPlusOneSelectResource {

    public static final String PATH = "/sqlannotation/n-plus-one-select/players";

    @Inject
    NPlusOneSelectService nPlusOneSelectService;

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String players() {
        return String.join(",", nPlusOneSelectService.findPlayersWithTeamName());
    }

}
