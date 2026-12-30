/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.quarkustest.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.quickperf.quarkus.quarkustest.jpa.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class PlayerService {

    @Inject
    EntityManager entityManager;

    // Two select statements: one for the players, and one for their teams (Quarkus sets a default batch fetch size)
    @Transactional
    public List<String> findPlayersWithTeamName() {
        List<Player> players = entityManager.createQuery("select p from Player p", Player.class).getResultList();
        return players.stream().map(player -> player.name + " of " + player.team.name).collect(Collectors.toList());
    }

    @Transactional
    public void addPlayer(long id) {
        Player player = new Player();
        player.id = id;
        player.name = "Player " + id;
        entityManager.persist(player);
    }

}
