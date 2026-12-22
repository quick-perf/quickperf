/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.quickperf.sql.nplusone.Entities.*;

import javax.persistence.EntityManager;
import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static java.util.stream.LongStream.rangeClosed;
import static org.quickperf.sql.nplusone.Answer.*;
import static org.quickperf.sql.nplusone.Scenario.noNPlusOneSelects;
import static org.quickperf.sql.nplusone.TestData.*;

/**
 * No N+1 selects: the number of SELECT statements does not depend on the number of rows, or there is one statement for
 * several rows.
 */
class NoNPlusOneSelectsScenarios {

    private NoNPlusOneSelectsScenarios() { }

    static List<Scenario> all() {
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.addAll(fetchingStrategies());
        scenarios.addAll(aFewKnownValues());
        scenarios.addAll(sameValues());
        return scenarios;
    }

    private static List<Scenario> fetchingStrategies() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(noNPlusOneSelects("JOIN FETCH")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.createQuery("SELECT p FROM Player p JOIN FETCH p.team", Player.class)
                                      .getResultList()
                                      .forEach(player -> player.team.getName()))
                .selectsWithThreeRows("Player")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("entity graph")
                .data(TestData::createPlayers)
                .code((em, rows) -> findPlayersWithAnEntityGraphOfTheirTeam(em).forEach(player -> player.team.getName()))
                .selectsWithThreeRows("Player")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("one query for the rows, another one for all their associations")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    List<Long> ids = findPlayers(em).stream().map(player -> player.id).collect(toList());
                    em.createQuery("SELECT p.team FROM Player p WHERE p.id IN (:ids)").setParameter("ids", ids).getResultList();
                    findPlayers(em).forEach(player -> player.team.getName());
                })
                .selectsWithThreeRows("Player", "Player(1, 2, 3)", "Player")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("@Fetch(SUBSELECT)")
                .data(TestData::createSupporters)
                .code((em, rows) -> {
                    for (Club club : em.createQuery("FROM Club", Club.class).getResultList()) {
                        club.stands.size();
                    }
                })
                .selectsWithThreeRows("Club", "Stand")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        // As many batches of the same size as the threshold
        scenarios.add(noNPlusOneSelects("@BatchSize(5)")
                .data(TestData::createSupporters)
                .code((em, rows) -> {
                    for (Supporter supporter : em.createQuery("FROM Supporter s ORDER BY s.id", Supporter.class).getResultList()) {
                        supporter.club.getName();
                    }
                })
                .selectsWithThreeRows("Supporter", "Club(1, 2, 3)")
                .defaultThreshold(wronglyReportedFrom(10))
                .thresholdOf3(wronglyReportedFrom(15)));

        // The SQL of the first page, without OFFSET, is different: it is not counted
        scenarios.add(noNPlusOneSelects("pages of five rows")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (int firstRow = 0; firstRow < rows; firstRow += 5) {
                        em.createQuery("FROM Player p ORDER BY p.id")
                          .setFirstResult(firstRow)
                          .setMaxResults(5)
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Player(5)")
                .defaultThreshold(wronglyReportedFrom(11))
                .thresholdOf3(wronglyReportedFrom(16)));

        return scenarios;
    }

    private static List<Scenario> aFewKnownValues() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(noNPlusOneSelects("two entities")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    em.find(Team.class, 1L);
                    em.find(Team.class, 2L);
                })
                .selectsWithThreeRows("Team(1)", "Team(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        // The same statements as an N+1 select with two rows
        scenarios.add(noNPlusOneSelects("two entities, after another SELECT")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    em.find(Player.class, 1L);
                    em.find(Team.class, 1L);
                    em.find(Team.class, 2L);
                })
                .selectsWithThreeRows("Player(1)", "Team(1)", "Team(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        // For example one entity read by the tested code, and another one read by an assertion
        scenarios.add(noNPlusOneSelects("two entities, read at two places of the code")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    em.find(Player.class, 1L);
                    em.find(Team.class, 1L);
                    em.find(Address.class, 1L);
                    em.find(Team.class, 2L);
                })
                .selectsWithThreeRows("Player(1)", "Team(1)", "Address(1)", "Team(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("home team and away team of one match")
                .data(TestData::createMatches)
                .code((em, rows) -> {
                    Match match = em.find(Match.class, 1L);
                    match.homeTeam.getName();
                    match.awayTeam.getName();
                })
                .selectsWithThreeRows("Match(1)", "Team(1)", "Team(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("the same query for two known values")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    findCountriesByName(em, "country1");
                    findCountriesByName(em, "unknown");
                })
                .selectsWithThreeRows("Country(country1)", "Country(unknown)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        // What save() of Spring Data JPA does for an entity with an id set by the application
        scenarios.add(noNPlusOneSelects("merge() of two new entities")
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    for (long id = 1; id <= 2; id++) {
                        Address address = new Address();
                        address.id = id;
                        em.merge(address);
                    }
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Address(1)", "Address(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("find() then remove() of two entities")
                .data(TestData::createCurrencies)
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    em.remove(em.find(Currency.class, 1L));
                    em.remove(em.find(Currency.class, 2L));
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Currency(1)", "Currency(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        scenarios.add(noNPlusOneSelects("three calls to the same method, without a loop")
                .data((em, rows) -> createPlayers(em, Math.max(rows, 3)))
                .code((em, rows) -> {
                    findPlayerWithTeam(em, 1);
                    findPlayerWithTeam(em, 2);
                    findPlayerWithTeam(em, 3);
                })
                .selectsWithThreeRows("Player(1)", "Team(1)", "Player(2)", "Team(2)", "Player(3)", "Team(3)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(wronglyReported()));

        // The test only inserts three rows, in three tables: Hibernate first reads the next ids of each table, twice
        scenarios.add(noNPlusOneSelects("@TableGenerator of three entities")
                .withNewDatabase()
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    em.persist(new Ticket());
                    em.persist(new Seat());
                    em.persist(new Gate());
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("id_generator(ticket)", "id_generator(ticket)"
                                    , "id_generator(seat)", "id_generator(seat)"
                                    , "id_generator(gate)", "id_generator(gate)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(wronglyReported()));

        return scenarios;
    }

    private static List<Scenario> sameValues() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(noNPlusOneSelects("the same SELECT with the same parameter value")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (int i = 1; i <= 4; i++) {
                        findCountriesByName(em, "country1");
                    }
                })
                .selectsWithThreeRows("Country(country1)", "Country(country1)", "Country(country1)", "Country(country1)")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        // Hibernate binds the id as a new array of bytes for each SELECT
        scenarios.add(noNPlusOneSelects("the same SELECT with the same binary id")
                .data(TestData::createMembers)
                .code((em, rows) -> {
                    for (int i = 1; i <= 4; i++) {
                        em.clear();
                        em.find(Badge.class, badgeId(1));
                    }
                })
                .selectsWithThreeRows("Badge(bytes 1)", "Badge(bytes 1)", "Badge(bytes 1)", "Badge(bytes 1)")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        // This code has N+1 selects, but this test data cannot show them: Hibernate loads the only team once
        scenarios.add(noNPlusOneSelects("lazy @ManyToOne, with the same team for all the players")
                .data(TestData::createPlayersOfTheSameTeam)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        return scenarios;
    }

    private static void findCountriesByName(EntityManager em, String name) {
        em.createQuery("FROM Country c WHERE c.name = :name").setParameter("name", name).getResultList();
    }

}
