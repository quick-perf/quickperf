/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.sqlannotation;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.quickperf.quarkus.quarkustest.jpa.entity.Team;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class NPlusOneSelectService {

    @Inject
    EntityManager entityManager;

    // An N+1 select: one select statement for the players, then one per player for its team, the same select statement
    // with a different team id. The players are selected without their teams, so that Hibernate does not batch the
    // selects of the teams as it does for PlayerService.
    @Transactional
    public List<String> findPlayersWithTeamName() {
        List<Object[]> players = entityManager.createQuery("select p.name, p.team.id from Player p order by p.id"
                                                         , Object[].class)
                                              .getResultList();
        List<String> playersWithTeamName = new ArrayList<>();
        for (Object[] player : players) {
            Team team = entityManager.find(Team.class, player[1]);
            playersWithTeamName.add(player[0] + " of " + team.name);
        }
        return playersWithTeamName;
    }

}
