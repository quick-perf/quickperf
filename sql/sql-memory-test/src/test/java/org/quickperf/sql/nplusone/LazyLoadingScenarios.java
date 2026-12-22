/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.hibernate.Hibernate;
import org.quickperf.sql.nplusone.Entities.*;

import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static java.util.stream.LongStream.rangeClosed;
import static org.quickperf.sql.nplusone.Answer.*;
import static org.quickperf.sql.nplusone.Scenario.nPlusOneSelects;
import static org.quickperf.sql.nplusone.TestData.*;

/**
 * N+1 selects: the code reads a lazy association of each row.
 */
class LazyLoadingScenarios {

    private LazyLoadingScenarios() { }

    static List<Scenario> all() {
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.addAll(oneAssociation());
        scenarios.addAll(oneAssociationReadInAnotherWay());
        scenarios.addAll(severalAssociations());
        return scenarios;
    }

    private static List<Scenario> oneAssociation() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("lazy @ManyToOne")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @OneToMany")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Team team : findTeams(em)) {
                        team.players.size();
                    }
                })
                .selectsWithThreeRows("Team", "Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @OneToMany with @LazyCollection(EXTRA)")
                .data(TestData::createSupporters)
                .code((em, rows) -> {
                    for (Club club : em.createQuery("FROM Club c ORDER BY c.id", Club.class).getResultList()) {
                        club.supporters.size();
                    }
                })
                .selectsWithThreeRows("Club", "Supporter(1)", "Supporter(2)", "Supporter(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToMany")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.sponsors.size();
                    }
                })
                .selectsWithThreeRows("Player", "Player_Sponsor(1)", "Player_Sponsor(2)", "Player_Sponsor(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @OneToOne, on the side of the foreign key")
                .data(TestData::createCoachesWithContract)
                .code((em, rows) -> {
                    for (Contract contract : em.createQuery("FROM Contract c ORDER BY c.id", Contract.class).getResultList()) {
                        contract.coach.getName();
                    }
                })
                .selectsWithThreeRows("Contract", "Coach(1)", "Coach(2)", "Coach(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("@ElementCollection")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.nicknames.size();
                    }
                })
                .selectsWithThreeRows("Player", "Player_nicknames(1)", "Player_nicknames(2)", "Player_nicknames(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne of an @Embeddable")
                .data((em, rows) -> {
                    createPlayers(em, rows);
                    for (long id = 1; id <= rows; id++) {
                        Transfer transfer = new Transfer();
                        transfer.id = id;
                        transfer.details.newTeam = em.find(Team.class, id);
                        em.persist(transfer);
                    }
                })
                .code((em, rows) -> {
                    for (Transfer transfer : em.createQuery("FROM Transfer t ORDER BY t.id", Transfer.class).getResultList()) {
                        transfer.details.newTeam.getName();
                    }
                })
                .selectsWithThreeRows("Transfer", "Team(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne to a class hierarchy")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Staff staff = id % 2 == 1 ? new Physio() : new Scout();
                        staff.id = id;
                        em.persist(staff);
                        Training training = new Training();
                        training.id = id;
                        training.organizer = staff;
                        em.persist(training);
                    }
                })
                .code((em, rows) -> {
                    for (Training training : em.createQuery("FROM Training t ORDER BY t.id", Training.class).getResultList()) {
                        training.organizer.getName();
                    }
                })
                .selectsWithThreeRows("Training", "Staff(1)", "Staff(2)", "Staff(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // The number of the shirt changes, not the team
        scenarios.add(nPlusOneSelects("lazy @ManyToOne to an entity with a composite id")
                .data((em, rows) -> {
                    for (long number = 1; number <= rows; number++) {
                        Shirt shirt = new Shirt();
                        shirt.id = new ShirtId(number, 7);
                        em.persist(shirt);
                        ShirtSale shirtSale = new ShirtSale();
                        shirtSale.id = number;
                        shirtSale.shirt = shirt;
                        em.persist(shirtSale);
                    }
                })
                .code((em, rows) -> {
                    for (ShirtSale shirtSale : em.createQuery("FROM ShirtSale s ORDER BY s.id", ShirtSale.class).getResultList()) {
                        shirtSale.shirt.getColor();
                    }
                })
                .selectsWithThreeRows("ShirtSale", "Shirt(1, 7)", "Shirt(2, 7)", "Shirt(3, 7)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne to an entity with a binary id")
                .data(TestData::createMembers)
                .code((em, rows) -> {
                    for (Member member : em.createQuery("FROM Member m ORDER BY m.id", Member.class).getResultList()) {
                        member.badge.getName();
                    }
                })
                .selectsWithThreeRows("Member", "Badge(bytes 1)", "Badge(bytes 2)", "Badge(bytes 3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // The children of the root are read with the same SELECT as the children of the other categories
        scenarios.add(nPlusOneSelects("tree, with the children of each node")
                .data(TestData::createCategories)
                .code((em, rows) -> {
                    for (Category category : em.find(Category.class, 0L).children) {
                        category.children.size();
                    }
                })
                .selectsWithThreeRows("Category(0)", "Category(0)", "Category(1)", "Category(2)", "Category(3)")
                .defaultThreshold(reported())
                .thresholdOf3(reported()));

        scenarios.add(nPlusOneSelects("chain of parents")
                .data(TestData::createChainOfCategories)
                .code((em, rows) -> {
                    Category category = em.find(Category.class, (long) rows);
                    while (category != null) {
                        category = category.getParent();
                    }
                })
                .selectsWithThreeRows("Category(3)", "Category(2)", "Category(1)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> oneAssociationReadInAnotherWay() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("lazy @ManyToOne read by hashCode()")
                .data((em, rows) -> {
                    createPlayers(em, rows);
                    for (long id = 1; id <= rows; id++) {
                        Goal goal = new Goal();
                        goal.id = id;
                        goal.team = em.find(Team.class, id);
                        em.persist(goal);
                    }
                })
                .code((em, rows) -> new HashSet<>(em.createQuery("FROM Goal g ORDER BY g.id", Goal.class).getResultList()))
                .selectsWithThreeRows("Goal", "Team(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne read from a stream of rows")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.createQuery("FROM Player p ORDER BY p.id", Player.class)
                                      .getResultStream()
                                      .forEach(player -> player.team.getName()))
                .selectsWithThreeRows("Player", "Team(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("JOIN FETCH of another association")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.createQuery("SELECT p FROM Player p JOIN FETCH p.team ORDER BY p.id", Player.class)
                                      .getResultList()
                                      .forEach(player -> player.address.getCity()))
                .selectsWithThreeRows("Player", "Address(1)", "Address(2)", "Address(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("entity graph without the association of the association")
                .data(TestData::createPlayers)
                .code((em, rows) -> findPlayersWithAnEntityGraphOfTheirTeam(em)
                                      .forEach(player -> player.team.getCountry().getName()))
                .selectsWithThreeRows("Player", "Country(1)", "Country(2)", "Country(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // For example a service method, with its own transaction, called for each player. It is reported because of the players:
        // the team is always the same.
        scenarios.add(nPlusOneSelects("one persistence context for each row, to read the same team")
                .data(TestData::createPlayersOfTheSameTeam)
                .code((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        EntityManager emOfTheRow = em.getEntityManagerFactory().createEntityManager();
                        findPlayerWithTeam(emOfTheRow, id);
                        emOfTheRow.close();
                    }
                })
                .selectsWithThreeRows("Player(1)", "Team(1)", "Player(2)", "Team(1)", "Player(3)", "Team(1)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> severalAssociations() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("two associations for each row")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                        player.address.getCity();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Address(1)", "Team(2)", "Address(2)", "Team(3)", "Address(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("nested loops")
                .data((em, rows) -> {
                    createPlayers(em, 2 * rows);
                    em.createQuery("FROM Player", Player.class).getResultList()
                      .forEach(player -> player.team = em.find(Team.class, (player.id + 1) / 2));
                })
                .code((em, rows) -> {
                    for (Team team : findTeams(em).subList(0, rows)) {
                        for (Player player : team.players) {
                            player.address.getCity();
                        }
                    }
                })
                .selectsWithThreeRows("Team"
                                    , "Player(1)", "Address(1)", "Address(2)"
                                    , "Player(2)", "Address(3)", "Address(4)"
                                    , "Player(3)", "Address(5)", "Address(6)")
                .defaultThreshold(reported())
                .thresholdOf3(reported()));

        // The country is already in the persistence context for the second row
        scenarios.add(nPlusOneSelects("chain of associations, with the same last entity for each row")
                .data((em, rows) -> {
                    createPlayers(em, rows);
                    Country country = em.find(Country.class, 1L);
                    findTeams(em).forEach(team -> team.country = country);
                })
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getCountry().getName();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Country(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("optional associations, null for some rows")
                .data((em, rows) -> {
                    createPlayers(em, rows);
                    for (Player player : findPlayers(em)) {
                        boolean withAddress = player.id % 4 == 1 || player.id % 4 == 3;
                        boolean withAgent   = player.id % 4 == 2 || player.id % 4 == 3;
                        player.address = withAddress ? player.address : null;
                        player.agent   = withAgent   ? player.agent   : null;
                    }
                })
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                        if (player.address != null) {
                            player.address.getCity();
                        }
                        if (player.agent != null) {
                            player.agent.getName();
                        }
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Address(1)", "Team(2)", "Agent(2)", "Team(3)", "Address(3)", "Agent(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne, and an IN list of another size for each row")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                        List<Long> ids = rangeClosed(1, player.id).boxed().collect(toList());
                        em.createQuery("SELECT a.city FROM Address a WHERE a.id IN (:ids)")
                          .setParameter("ids", ids)
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Address(1)", "Team(2)", "Address(1, 2)", "Team(3)", "Address(1, 2, 3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // The SELECT is not the same for a player and for a team: each of them needs enough rows
        scenarios.add(nPlusOneSelects("association to an entity of another table from one row to the next")
                .data((em, rows) -> {
                    createPlayers(em, rows);
                    for (long id = 1; id <= rows; id++) {
                        Award award = new Award();
                        award.id = id;
                        award.winner = id % 2 == 1 ? em.find(Player.class, id) : em.find(Team.class, id);
                        em.persist(award);
                    }
                })
                .code((em, rows) -> {
                    for (Award award : em.createQuery("FROM Award a ORDER BY a.id", Award.class).getResultList()) {
                        Hibernate.initialize(award.winner);
                    }
                })
                .selectsWithThreeRows("Award", "Player(1)", "Team(2)", "Player(3)")
                .defaultThreshold(missedBelow(3))
                .thresholdOf3(missedBelow(5)));

        return scenarios;
    }

}
