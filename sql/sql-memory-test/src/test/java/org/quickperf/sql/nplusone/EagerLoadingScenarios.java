/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.quickperf.sql.nplusone.Entities.*;

import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;

import static org.quickperf.sql.nplusone.Answer.*;
import static org.quickperf.sql.nplusone.Scenario.nPlusOneSelects;
import static org.quickperf.sql.nplusone.TestData.*;

/**
 * N+1 selects: Hibernate loads an association of each row, or the row itself, during the execution of the query.
 */
class EagerLoadingScenarios {

    private EagerLoadingScenarios() { }

    static List<Scenario> all() {
        List<Scenario> scenarios = new ArrayList<>();
        scenarios.addAll(eagerAssociations());
        scenarios.addAll(lazyAssociationsThatHibernateLoadsEagerly());
        scenarios.addAll(rowsThemselves());
        return scenarios;
    }

    private static List<Scenario> eagerAssociations() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("eager @ManyToOne with a JPQL query")
                .data(TestData::createMatches)
                .code((em, rows) -> em.createQuery("FROM Match m ORDER BY m.id").getResultList())
                .selectsWithThreeRows("Match", "Stadium(1)", "Stadium(2)", "Stadium(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("eager @ManyToOne with a Criteria query")
                .data(TestData::createMatches)
                .code((em, rows) -> {
                    CriteriaQuery<Match> query = em.getCriteriaBuilder().createQuery(Match.class);
                    Root<Match> match = query.from(Match.class);
                    query.select(match).orderBy(em.getCriteriaBuilder().asc(match.get("id")));
                    em.createQuery(query).getResultList();
                })
                .selectsWithThreeRows("Match", "Stadium(1)", "Stadium(2)", "Stadium(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("eager @ManyToOne with a native query")
                .data(TestData::createMatches)
                .code((em, rows) -> em.createNativeQuery("SELECT * FROM Match ORDER BY id", Match.class).getResultList())
                .selectsWithThreeRows("Match", "Stadium(1)", "Stadium(2)", "Stadium(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("eager @OneToMany with a JPQL query")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Round round = new Round();
                        round.id = id;
                        em.persist(round);
                        Tournament tournament = new Tournament();
                        tournament.id = id;
                        tournament.rounds.add(round);
                        em.persist(tournament);
                    }
                })
                .code((em, rows) -> em.createQuery("FROM Tournament t ORDER BY t.id").getResultList())
                .selectsWithThreeRows("Tournament", "Round(3)", "Round(2)", "Round(1)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("eager @ElementCollection with a JPQL query")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Sport sport = new Sport();
                        sport.id = id;
                        sport.rules.add("rule");
                        em.persist(sport);
                    }
                })
                .code((em, rows) -> em.createQuery("FROM Sport s ORDER BY s.id").getResultList())
                .selectsWithThreeRows("Sport", "Sport_rules(3)", "Sport_rules(2)", "Sport_rules(1)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> lazyAssociationsThatHibernateLoadsEagerly() {
        List<Scenario> scenarios = new ArrayList<>();

        scenarios.add(nPlusOneSelects("lazy @OneToOne with mappedBy")
                .data(TestData::createCoachesWithContract)
                .code((em, rows) -> em.createQuery("FROM Coach c ORDER BY c.id").getResultList())
                .selectsWithThreeRows("Coach", "Contract(1)", "Contract(2)", "Contract(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @OneToOne with mappedBy, null for each row")
                .data(TestData::createCoaches)
                .code((em, rows) -> em.createQuery("FROM Coach c ORDER BY c.id").getResultList())
                .selectsWithThreeRows("Coach", "Contract(1)", "Contract(2)", "Contract(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne with @NotFound(IGNORE)")
                .data((em, rows) -> {
                    createMatches(em, rows);
                    for (long id = 1; id <= rows; id++) {
                        Booking booking = new Booking();
                        booking.id = id;
                        booking.stadium = em.find(Stadium.class, id);
                        em.persist(booking);
                    }
                })
                .code((em, rows) -> em.createQuery("FROM Booking b ORDER BY b.id").getResultList())
                .selectsWithThreeRows("Booking", "Stadium(1)", "Stadium(2)", "Stadium(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        scenarios.add(nPlusOneSelects("lazy @ManyToOne referencing a column that is not the primary key")
                .data((em, rows) -> {
                    for (long id = 1; id <= rows; id++) {
                        Kit kit = new Kit();
                        kit.id = id;
                        kit.reference = "R" + id;
                        em.persist(kit);
                        KitOrder kitOrder = new KitOrder();
                        kitOrder.id = id;
                        kitOrder.kit = kit;
                        em.persist(kitOrder);
                    }
                })
                .code((em, rows) -> em.createQuery("FROM KitOrder k ORDER BY k.id").getResultList())
                .selectsWithThreeRows("KitOrder", "Kit(R1)", "Kit(R2)", "Kit(R3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    private static List<Scenario> rowsThemselves() {
        List<Scenario> scenarios = new ArrayList<>();

        // The first SELECT only reads the ids of the players
        scenarios.add(nPlusOneSelects("SELECT NEW with an entity as constructor argument")
                .data(TestData::createPlayers)
                .code((em, rows) -> em.createQuery("SELECT NEW " + PlayerDto.class.getName() + "(p) FROM Player p ORDER BY p.id")
                                      .getResultList())
                .selectsWithThreeRows("Player", "Player(1)", "Player(2)", "Player(3)")
                .defaultThreshold(reported())
                .thresholdOf3(missedBelow(3)));

        return scenarios;
    }

    // Public, for Hibernate
    public static class PlayerDto {

        final Long id;

        public PlayerDto(Player player) {
            this.id = player.id;
        }

    }

}
