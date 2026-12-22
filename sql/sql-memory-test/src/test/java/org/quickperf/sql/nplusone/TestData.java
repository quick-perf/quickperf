/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.hibernate.Session;
import org.quickperf.sql.nplusone.Entities.*;

import javax.persistence.EntityGraph;
import javax.persistence.EntityManager;
import java.util.List;
import java.util.UUID;

/**
 * The rows inserted before the scenarios, and the queries that several scenarios use.
 */
class TestData {

    private TestData() { }

    // Each player has their own team, address, agent and sponsor. Each team has its own country.
    static void createPlayers(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {

            Country country = new Country();
            country.id = id;
            country.name = "country" + id;
            em.persist(country);

            Team team = new Team();
            team.id = id;
            team.country = country;
            em.persist(team);

            Address address = new Address();
            address.id = id;
            em.persist(address);

            Agent agent = new Agent();
            agent.id = id;
            em.persist(agent);

            Sponsor sponsor = new Sponsor();
            sponsor.id = id;
            em.persist(sponsor);

            Player player = new Player();
            player.id = id;
            player.team = team;
            player.address = address;
            player.agent = agent;
            player.nicknames.add("nickname" + id);
            player.sponsors.add(sponsor);
            em.persist(player);

        }
    }

    static void createPlayersOfTheSameTeam(EntityManager em, int rows) {
        createPlayers(em, rows);
        Team team = em.find(Team.class, 1L);
        findPlayers(em).forEach(player -> player.team = team);
    }

    static void createMatches(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {

            Team homeTeam = new Team();
            homeTeam.id = 2 * id - 1;
            em.persist(homeTeam);

            Team awayTeam = new Team();
            awayTeam.id = 2 * id;
            em.persist(awayTeam);

            Stadium stadium = new Stadium();
            stadium.id = id;
            em.persist(stadium);

            Match match = new Match();
            match.id = id;
            match.stadium = stadium;
            match.homeTeam = homeTeam;
            match.awayTeam = awayTeam;
            em.persist(match);

        }
    }

    static void createSupporters(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {

            Stand stand = new Stand();
            stand.id = id;
            em.persist(stand);

            Club club = new Club();
            club.id = id;
            club.stands.add(stand);
            em.persist(club);

            Supporter supporter = new Supporter();
            supporter.id = id;
            supporter.club = club;
            em.persist(supporter);

        }
    }

    static void createLeagues(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {

            Season season = new Season();
            season.id = id;
            em.persist(season);

            League league = new League();
            league.id = id;
            league.seasons.add(season);
            em.persist(league);

        }
    }

    static void createCurrencies(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {
            Currency currency = new Currency();
            currency.id = id;
            currency.code = "C" + id;
            em.persist(currency);
        }
    }

    static void createCategories(EntityManager em, int rows) {
        Category root = new Category();
        root.id = 0L;
        em.persist(root);
        for (long id = 1; id <= rows; id++) {
            Category category = new Category();
            category.id = id;
            category.parent = root;
            em.persist(category);
        }
    }

    static void createChainOfCategories(EntityManager em, int rows) {
        Category parent = null;
        for (long id = 1; id <= rows; id++) {
            Category category = new Category();
            category.id = id;
            category.parent = parent;
            em.persist(category);
            parent = category;
        }
    }

    static void createCoaches(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {
            Coach coach = new Coach();
            coach.id = id;
            em.persist(coach);
        }
    }

    static void createCoachesWithContract(EntityManager em, int rows) {
        createCoaches(em, rows);
        for (long id = 1; id <= rows; id++) {
            Contract contract = new Contract();
            contract.id = id;
            contract.coach = em.find(Coach.class, id);
            em.persist(contract);
        }
    }

    static void createMembers(EntityManager em, int rows) {
        for (long id = 1; id <= rows; id++) {

            Badge badge = new Badge();
            badge.id = badgeId(id);
            em.persist(badge);

            Member member = new Member();
            member.id = id;
            member.badge = badge;
            em.persist(member);

        }
    }

    static UUID badgeId(long id) {
        return new UUID(0, id);
    }

    static void loadCurrenciesByNaturalId(EntityManager em, int rows) {
        Session session = em.unwrap(Session.class);
        for (int number = 1; number <= rows; number++) {
            session.bySimpleNaturalId(Currency.class).load("C" + number);
        }
    }

    static List<Player> findPlayers(EntityManager em) {
        return em.createQuery("FROM Player p ORDER BY p.id", Player.class).getResultList();
    }

    static List<Player> findPlayersWithAnEntityGraphOfTheirTeam(EntityManager em) {
        EntityGraph<Player> graph = em.createEntityGraph(Player.class);
        graph.addAttributeNodes("team");
        return em.createQuery("FROM Player p ORDER BY p.id", Player.class)
                 .setHint("javax.persistence.fetchgraph", graph)
                 .getResultList();
    }

    static List<Team> findTeams(EntityManager em) {
        return em.createQuery("FROM Team t ORDER BY t.id", Team.class).getResultList();
    }

    static void findPlayerWithTeam(EntityManager em, long id) {
        em.find(Player.class, id).team.getName();
    }

    static <T> List<T> findWithQueryCache(EntityManager em, String query, Class<T> type) {
        return em.createQuery(query, type).setHint("org.hibernate.cacheable", true).getResultList();
    }

}
