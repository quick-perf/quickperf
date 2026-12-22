/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.quickperf.sql.nplusone.Entities.*;

import java.util.ArrayList;
import java.util.List;

import static org.quickperf.sql.nplusone.Answer.*;
import static org.quickperf.sql.nplusone.Scenario.nPlusOneSelects;
import static org.quickperf.sql.nplusone.Scenario.noNPlusOneSelects;
import static org.quickperf.sql.nplusone.TestData.*;

/**
 * The entities, the ids of a collection or the results of a query come from the second-level cache. The first SELECT, the
 * "1" of N+1, is then often not executed.
 */
class SecondLevelCacheScenarios {

    private SecondLevelCacheScenarios() { }

    static List<Scenario> all() {
        List<Scenario> scenarios = new ArrayList<>();

        Scenario.Step findAgentOfEachPlayer = (em, rows) -> {
            for (Player player : findPlayers(em)) {
                player.agent.getName();
            }
        };

        scenarios.add(nPlusOneSelects("lazy @ManyToOne to a cacheable entity, empty cache")
                .data(TestData::createPlayers)
                .code(findAgentOfEachPlayer)
                .selectsWithThreeRows("Player", "Agent(1)", "Agent(2)", "Agent(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne to a cacheable entity, removed from the cache by a bulk UPDATE")
                .data(TestData::createPlayers)
                .cacheWarmedUpBy((em, rows) -> {
                    findAgentOfEachPlayer.execute(em, rows);
                    em.getTransaction().begin();
                    em.createQuery("UPDATE Agent a SET a.name = 'name'").executeUpdate();
                    em.getTransaction().commit();
                })
                .code(findAgentOfEachPlayer)
                .selectsWithThreeRows("Player", "Agent(1)", "Agent(2)", "Agent(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(noNPlusOneSelects("lazy @ManyToOne to a cacheable entity, all the entities in the cache")
                .data(TestData::createPlayers)
                .cacheWarmedUpBy(findAgentOfEachPlayer)
                .code(findAgentOfEachPlayer)
                .selectsWithThreeRows("Player")
                .defaultThreshold(notReported())
                .thresholdOf3(notReported()));

        scenarios.add(nPlusOneSelects("two associations for each row, some entities in the cache")
                .data(TestData::createPlayers)
                .cacheWarmedUpBy((em, rows) -> {
                    for (long id = 2; id <= rows; id += 2) {
                        em.find(Agent.class, id);
                    }
                })
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        player.team.getName();
                        player.agent.getName();
                    }
                })
                .selectsWithThreeRows("Player", "Team(1)", "Agent(1)", "Team(2)", "Team(3)", "Agent(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findSeasonsOfEachLeague = (em, rows) -> {
            for (League league : findWithQueryCache(em, "FROM League l ORDER BY l.id", League.class)) {
                league.seasons.size();
            }
        };

        scenarios.add(nPlusOneSelects("entities in the cache, but not their @OneToMany")
                .data(TestData::createLeagues)
                .cacheWarmedUpBy(findSeasonsOfEachLeague)
                .code(findSeasonsOfEachLeague)
                .selectsWithThreeRows("Season(1)", "Season(2)", "Season(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findTagsOfEachLeague = (em, rows) -> {
            for (League league : findWithQueryCache(em, "FROM League l ORDER BY l.id", League.class)) {
                league.tags.size();
            }
        };

        scenarios.add(nPlusOneSelects("entities in the cache, but not their @ElementCollection")
                .data(TestData::createLeagues)
                .cacheWarmedUpBy(findTagsOfEachLeague)
                .code(findTagsOfEachLeague)
                .selectsWithThreeRows("League_tags(1)", "League_tags(2)", "League_tags(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findReferees = (em, rows) ->
                findWithQueryCache(em, "FROM Referee r ORDER BY r.id", Referee.class);

        scenarios.add(nPlusOneSelects("entities in the cache, but not their eager @ManyToOne")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Country country = new Country();
                        country.id = id;
                        em.persist(country);
                        Referee referee = new Referee();
                        referee.id = id;
                        referee.country = country;
                        em.persist(referee);
                    }
                })
                .cacheWarmedUpBy(findReferees)
                .code(findReferees)
                .selectsWithThreeRows("Country(1)", "Country(2)", "Country(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findCaptains = (em, rows) ->
                findWithQueryCache(em, "FROM Captain c ORDER BY c.id", Captain.class);

        scenarios.add(nPlusOneSelects("entities in the cache, but not their @OneToOne with mappedBy")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Captain captain = new Captain();
                        captain.id = id;
                        em.persist(captain);
                        Armband armband = new Armband();
                        armband.id = id;
                        armband.captain = captain;
                        em.persist(armband);
                    }
                })
                .cacheWarmedUpBy(findCaptains)
                .code(findCaptains)
                .selectsWithThreeRows("Armband(1)", "Armband(2)", "Armband(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findTrophiesOfALeague = (em, rows) -> em.find(League.class, 1L).trophies.size();

        scenarios.add(nPlusOneSelects("collection in the cache, but not its entities")
                .data((em, rows) -> {
                    League league = new League();
                    league.id = 1L;
                    for (long id = 1; id <= rows; id++) {
                        Trophy trophy = new Trophy();
                        trophy.id = id;
                        em.persist(trophy);
                        league.trophies.add(trophy);
                    }
                    em.persist(league);
                })
                .cacheWarmedUpBy(findTrophiesOfALeague)
                .code(findTrophiesOfALeague)
                .selectsWithThreeRows("Trophy(1)", "Trophy(2)", "Trophy(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // The query cache of Hibernate 5 only contains the ids of the entities. Since Hibernate 6.5, it depends on
        // hibernate.cache.query_cache_layout.
        Scenario.Step findStadiums = (em, rows) ->
                findWithQueryCache(em, "FROM Stadium s ORDER BY s.id", Stadium.class);

        scenarios.add(nPlusOneSelects("results of a query in the cache, but not the entities")
                .data(TestData::createMatches)
                .cacheWarmedUpBy(findStadiums)
                .code(findStadiums)
                .selectsWithThreeRows("Stadium(1)", "Stadium(2)", "Stadium(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        Scenario.Step findPlayersWithTheirTeam = (em, rows) ->
                findWithQueryCache(em, "SELECT p FROM Player p JOIN FETCH p.team ORDER BY p.id", Player.class)
                        .forEach(player -> player.team.getName());

        scenarios.add(nPlusOneSelects("JOIN FETCH, lost when the results of the query are in the cache")
                .data(TestData::createPlayers)
                .cacheWarmedUpBy(findPlayersWithTheirTeam)
                .code(findPlayersWithTheirTeam)
                .selectsWithThreeRows("Player(1)", "Player(2)", "Player(3)", "Team(1)", "Team(2)", "Team(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("natural ids in the cache, but not the entities")
                .data(TestData::createCurrencies)
                .cacheWarmedUpBy(TestData::loadCurrenciesByNaturalId)
                .code(TestData::loadCurrenciesByNaturalId)
                .selectsWithThreeRows("Currency(1)", "Currency(2)", "Currency(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // Two entities were evicted from the cache: the number of SELECTs does not depend on the number of players
        scenarios.add(noNPlusOneSelects("lazy @ManyToOne to a cacheable entity, all the entities in the cache except two")
                .data(TestData::createPlayers)
                .cacheWarmedUpBy((em, rows) -> {
                    for (long id = 3; id <= rows; id++) {
                        em.find(Agent.class, id);
                    }
                })
                .code(findAgentOfEachPlayer)
                .selectsWithThreeRows("Player", "Agent(1)", "Agent(2)")
                .defaultThreshold(wronglyReported())
                .thresholdOf3(notReported()));

        return scenarios;
    }

}
