/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.hibernate.Session;
import org.quickperf.sql.nplusone.Entities.*;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.toList;
import static java.util.stream.LongStream.rangeClosed;
import static org.quickperf.sql.nplusone.Answer.*;
import static org.quickperf.sql.nplusone.Scenario.nPlusOneSelects;
import static org.quickperf.sql.nplusone.TestData.*;

/**
 * N+1 selects: the code executes a query, or an operation of the <code>EntityManager</code>, for each row.
 */
class StatementInALoopScenarios {

    private StatementInALoopScenarios() { }

    static List<Scenario> all() {
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.addAll(queriesInALoop());
        scenarios.addAll(jdbcQueriesInALoop());
        scenarios.addAll(entityManagerOperationsInALoop());
        scenarios.addAll(queriesNeverReported());
        return scenarios;
    }

    private static List<Scenario> queriesInALoop() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("JPQL query in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Team team : findTeams(em)) {
                        em.createQuery("SELECT COUNT(p) FROM Player p WHERE p.team = :team")
                          .setParameter("team", team)
                          .getSingleResult();
                    }
                })
                .selectsWithThreeRows("Team", "Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // For example the import of a file. A threshold of 3 always misses it: there are only two different values, even
        // with 20 lines.
        scenarios.add(nPlusOneSelects("JPQL query in a loop, with only two different parameter values")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (int line = 1; line <= rows; line++) {
                        em.createQuery("FROM Country c WHERE c.name = :name")
                          .setParameter("name", line % 2 == 1 ? "country1" : "country2")
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Country(country1)", "Country(country2)", "Country(country1)")
                .defaultThreshold(reported())
                .thresholdOf3(alwaysMissed()));

        scenarios.add(nPlusOneSelects("native query in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Team team : findTeams(em)) {
                        em.createNativeQuery("SELECT COUNT(*) FROM Player WHERE team_id = ?1")
                          .setParameter(1, team.id)
                          .getSingleResult();
                    }
                })
                .selectsWithThreeRows("Team", "Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("Criteria query on a text in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (int number = 1; number <= rows; number++) {
                        CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
                        CriteriaQuery<Country> query = criteriaBuilder.createQuery(Country.class);
                        Root<Country> country = query.from(Country.class);
                        query.select(country)
                             .where(criteriaBuilder.equal(country.get("name"), "country" + number));
                        em.createQuery(query).getResultList();
                    }
                })
                .selectsWithThreeRows("Country(country1)", "Country(country2)", "Country(country3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // Hibernate executes the pending INSERT before each query
        scenarios.add(nPlusOneSelects("query verifying that the row does not exist, before each INSERT")
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    for (long id = 1; id <= rows; id++) {
                        long count = em.createQuery("SELECT COUNT(c) FROM Country c WHERE c.name = :name", Long.class)
                                       .setParameter("name", "country" + id)
                                       .getSingleResult();
                        if (count == 0) {
                            Country country = new Country();
                            country.id = id;
                            country.name = "country" + id;
                            em.persist(country);
                        }
                    }
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Country(country1)", "Country(country2)", "Country(country3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> jdbcQueriesInALoop() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("JDBC, with a new PreparedStatement for each row")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.unwrap(Session.class).doWork(connection -> {
                    for (long teamId = 1; teamId <= rows; teamId++) {
                        try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM Player WHERE team_id = ?")) {
                            statement.setLong(1, teamId);
                            statement.executeQuery().close();
                        }
                    }
                }))
                .selectsWithThreeRows("Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("JDBC, with the same PreparedStatement for all the rows")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.unwrap(Session.class).doWork(connection -> {
                    try (PreparedStatement statement = connection.prepareStatement("SELECT id FROM Player WHERE team_id = ?")) {
                        for (long teamId = 1; teamId <= rows; teamId++) {
                            statement.setLong(1, teamId);
                            statement.executeQuery().close();
                        }
                    }
                }))
                .selectsWithThreeRows("Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> entityManagerOperationsInALoop() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("find() in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        em.find(Address.class, id);
                    }
                })
                .selectsWithThreeRows("Address(1)", "Address(2)", "Address(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // Two SELECTs for each row: the id from the natural id, then the entity from the id
        scenarios.add(nPlusOneSelects("load by natural id in a loop")
                .data(TestData::createCurrencies)
                .code(TestData::loadCurrenciesByNaturalId)
                .selectsWithThreeRows("Currency(C1)", "Currency(1)", "Currency(C2)", "Currency(2)", "Currency(C3)", "Currency(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // What saveAll() of Spring Data JPA does for entities with an id set by the application
        scenarios.add(nPlusOneSelects("merge() of new entities in a loop")
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    for (long id = 1; id <= rows; id++) {
                        Address address = new Address();
                        address.id = id;
                        em.merge(address);
                    }
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Address(1)", "Address(2)", "Address(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // What deleteAllById() of Spring Data JPA does
        scenarios.add(nPlusOneSelects("find() then remove() in a loop")
                .data(TestData::createCurrencies)
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    for (long id = 1; id <= rows; id++) {
                        em.remove(em.find(Currency.class, id));
                    }
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Currency(1)", "Currency(2)", "Currency(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("refresh() in a loop")
                .data(TestData::createCurrencies)
                .code((em, rows) -> {
                    for (Currency currency : em.createQuery("FROM Currency c ORDER BY c.id", Currency.class).getResultList()) {
                        em.refresh(currency);
                    }
                })
                .selectsWithThreeRows("Currency", "Currency(1)", "Currency(2)", "Currency(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        // Hibernate loads the items of each shelf, to delete them
        scenarios.add(nPlusOneSelects("remove() of one entity, with a cascade to the children of its children")
                .data((em, rows) -> {
                    Shop shop = new Shop();
                    shop.id = 1L;
                    for (long id = 1; id <= rows; id++) {
                        Item item = new Item();
                        item.id = id;
                        Shelf shelf = new Shelf();
                        shelf.id = id;
                        shelf.items.add(item);
                        shop.shelves.add(shelf);
                    }
                    em.persist(shop);
                })
                .code((em, rows) -> {
                    em.getTransaction().begin();
                    em.remove(em.find(Shop.class, 1L));
                    em.getTransaction().commit();
                })
                .selectsWithThreeRows("Shop(1)", "Shelf(1)", "Item(1)", "Item(2)", "Item(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> queriesNeverReported() {
        List<Scenario> scenarios = new ArrayList<>();

        // ExpectNoDuplicateSelects reports it
        scenarios.add(nPlusOneSelects("JPQL query in a loop, with the same parameter value for each row")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        em.createQuery("FROM Country c WHERE c.name = :name")
                          .setParameter("name", "country1")
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Player", "Country(country1)", "Country(country1)", "Country(country1)")
                .defaultThreshold(alwaysMissed())
                .thresholdOf3(alwaysMissed()));

        // For example findAllById() of Spring Data JPA. The SQL contains one question mark for each value.
        scenarios.add(nPlusOneSelects("query in a loop, with an IN list of another size for each row")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Player player : findPlayers(em)) {
                        List<Long> ids = rangeClosed(1, player.id).boxed().collect(toList());
                        em.createQuery("FROM Address a WHERE a.id IN (:ids)")
                          .setParameter("ids", ids)
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Player", "Address(1)", "Address(1, 2)", "Address(1, 2, 3)")
                .defaultThreshold(alwaysMissed())
                .thresholdOf3(alwaysMissed()));

        // Hibernate 5 writes the numbers of a Criteria query in the SQL, Hibernate 6 binds them
        scenarios.add(nPlusOneSelects("Criteria query on a number in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Team team : findTeams(em)) {
                        CriteriaBuilder criteriaBuilder = em.getCriteriaBuilder();
                        CriteriaQuery<Long> query = criteriaBuilder.createQuery(Long.class);
                        Root<Player> player = query.from(Player.class);
                        query.select(criteriaBuilder.count(player))
                             .where(criteriaBuilder.equal(player.get("team").get("id"), team.id));
                        em.createQuery(query).getSingleResult();
                    }
                })
                .selectsWithThreeRows("Team", "Player", "Player", "Player")
                .defaultThreshold(alwaysMissed())
                .thresholdOf3(alwaysMissed()));

        scenarios.add(nPlusOneSelects("JDBC, with the value written in the SQL")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.unwrap(Session.class).doWork(connection -> {
                    for (long teamId = 1; teamId <= rows; teamId++) {
                        try (Statement statement = connection.createStatement()) {
                            statement.executeQuery("SELECT id FROM Player WHERE team_id = " + teamId).close();
                        }
                    }
                }))
                .selectsWithThreeRows("Player", "Player", "Player")
                .defaultThreshold(alwaysMissed())
                .thresholdOf3(alwaysMissed()));

        // The SQL text does not change, but QuickPerf does not count a query starting with WITH as a SELECT
        scenarios.add(nPlusOneSelects("query starting with WITH in a loop")
                .data(TestData::createPlayers)
                .code((em, rows) -> {
                    for (Team team : findTeams(em)) {
                        em.createNativeQuery("WITH t(id) AS (SELECT id FROM Player WHERE team_id = ?1) SELECT id FROM t")
                          .setParameter(1, team.id)
                          .getResultList();
                    }
                })
                .selectsWithThreeRows("Team", "Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(alwaysMissed())
                .thresholdOf3(alwaysMissed()));

        return scenarios;
    }

}
