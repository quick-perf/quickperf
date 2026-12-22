/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.hibernate.annotations.Any;
import org.hibernate.annotations.AnyMetaDef;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.LazyCollection;
import org.hibernate.annotations.LazyCollectionOption;
import org.hibernate.annotations.MetaValue;
import org.hibernate.annotations.NaturalId;
import org.hibernate.annotations.NaturalIdCache;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

import javax.persistence.Cacheable;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;
import javax.persistence.TableGenerator;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * The entities of {@link NPlusOneSelectScenariosTest}. The name of each entity is also the name of its table.
 */
class Entities {

    static final Class<?>[] ALL = {
              Country.class, Address.class, Agent.class, Sponsor.class, Team.class, Player.class
            , Stadium.class, Match.class, Award.class
            , Coach.class, Contract.class
            , Club.class, Stand.class, Supporter.class
            , League.class, Season.class, Trophy.class, Referee.class, Currency.class
            , Ticket.class, Seat.class, Gate.class
            , Category.class, Transfer.class, Goal.class, Staff.class, Physio.class, Scout.class, Training.class
            , Shirt.class, ShirtSale.class, Badge.class, Member.class
            , Tournament.class, Round.class, Sport.class, Booking.class, Kit.class, KitOrder.class
            , Shop.class, Shelf.class, Item.class, Captain.class, Armband.class
    };

    private Entities() { }

    @Entity(name = "Country")
    static class Country {

        @Id Long id;

        String name;

        String getName() { return name; }

    }

    @Entity(name = "Address")
    static class Address {

        @Id Long id;

        String city;

        String getCity() { return city; }

    }

    @Entity(name = "Agent")
    @Cacheable
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    static class Agent {

        @Id Long id;

        String name;

        String getName() { return name; }

    }

    @Entity(name = "Sponsor")
    static class Sponsor {

        @Id Long id;

    }

    @Entity(name = "Team")
    static class Team {

        @Id Long id;

        String name;

        @ManyToOne(fetch = FetchType.LAZY) Country country;

        @OneToMany(mappedBy = "team") @OrderBy("id") List<Player> players = new ArrayList<>();

        String getName() { return name; }

        Country getCountry() { return country; }

    }

    @Entity(name = "Player")
    static class Player {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Team team;

        @ManyToOne(fetch = FetchType.LAZY) Address address;

        @ManyToOne(fetch = FetchType.LAZY) Agent agent;

        @ElementCollection Set<String> nicknames = new HashSet<>();

        @ManyToMany Set<Sponsor> sponsors = new HashSet<>();

    }

    @Entity(name = "Stadium")
    static class Stadium {

        @Id Long id;

    }

    @Entity(name = "Match")
    static class Match {

        @Id Long id;

        @ManyToOne(fetch = FetchType.EAGER) Stadium stadium;

        @ManyToOne(fetch = FetchType.LAZY) Team homeTeam;

        @ManyToOne(fetch = FetchType.LAZY) Team awayTeam;

    }

    // The winner is a player or a team, in two tables without inheritance
    @Entity(name = "Award")
    static class Award {

        @Id Long id;

        @Any(metaColumn = @Column(name = "winner_type"), fetch = FetchType.LAZY)
        @AnyMetaDef(idType = "long", metaType = "string", metaValues = {
                  @MetaValue(value = "PLAYER", targetEntity = Player.class)
                , @MetaValue(value = "TEAM", targetEntity = Team.class)})
        @JoinColumn(name = "winner_id")
        Object winner;

    }

    @Entity(name = "Coach")
    static class Coach {

        @Id Long id;

        // The foreign key is in the Contract table: Hibernate has to execute a SELECT to know if there is a contract
        @OneToOne(mappedBy = "coach", fetch = FetchType.LAZY) Contract contract;

        String name;

        String getName() { return name; }

    }

    @Entity(name = "Contract")
    static class Contract {

        @Id Long id;

        @OneToOne(fetch = FetchType.LAZY) Coach coach;

    }

    @Entity(name = "Club")
    @BatchSize(size = 5)
    static class Club {

        @Id Long id;

        String name;

        @OneToMany @JoinColumn(name = "club_id") @Fetch(FetchMode.SUBSELECT) List<Stand> stands = new ArrayList<>();

        // size() executes a SELECT COUNT, without loading the supporters
        @OneToMany(mappedBy = "club") @LazyCollection(LazyCollectionOption.EXTRA) List<Supporter> supporters = new ArrayList<>();

        String getName() { return name; }

    }

    @Entity(name = "Stand")
    static class Stand {

        @Id Long id;

    }

    @Entity(name = "Supporter")
    static class Supporter {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Club club;

    }

    @Entity(name = "League")
    @Cacheable
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    static class League {

        @Id Long id;

        // Not in the cache
        @OneToMany @JoinColumn(name = "league_id") List<Season> seasons = new ArrayList<>();

        // The cache only contains the ids of the trophies: the Trophy entity is not cacheable
        @OneToMany @JoinColumn(name = "league_id") @OrderBy("id")
        @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
        List<Trophy> trophies = new ArrayList<>();

        // Not in the cache
        @ElementCollection Set<String> tags = new HashSet<>();

    }

    @Entity(name = "Season")
    static class Season {

        @Id Long id;

    }

    @Entity(name = "Trophy")
    static class Trophy {

        @Id Long id;

    }

    @Entity(name = "Referee")
    @Cacheable
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    static class Referee {

        @Id Long id;

        // Not cacheable
        @ManyToOne(fetch = FetchType.EAGER) Country country;

    }

    // The natural id cache only contains the ids: the entity is not cacheable
    @Entity(name = "Currency")
    @NaturalIdCache
    static class Currency {

        @Id Long id;

        @NaturalId String code;

    }

    @Entity(name = "Ticket")
    static class Ticket {

        @Id
        @GeneratedValue(strategy = GenerationType.TABLE, generator = "ticket")
        @TableGenerator(name = "ticket", table = "id_generator", pkColumnValue = "ticket")
        Long id;

    }

    @Entity(name = "Seat")
    static class Seat {

        @Id
        @GeneratedValue(strategy = GenerationType.TABLE, generator = "seat")
        @TableGenerator(name = "seat", table = "id_generator", pkColumnValue = "seat")
        Long id;

    }

    @Entity(name = "Gate")
    static class Gate {

        @Id
        @GeneratedValue(strategy = GenerationType.TABLE, generator = "gate")
        @TableGenerator(name = "gate", table = "id_generator", pkColumnValue = "gate")
        Long id;

    }

    @Entity(name = "Category")
    static class Category {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Category parent;

        @OneToMany(mappedBy = "parent") @OrderBy("id") List<Category> children = new ArrayList<>();

        Category getParent() { return parent; }

    }

    @Entity(name = "Transfer")
    static class Transfer {

        @Id Long id;

        @Embedded TransferDetails details = new TransferDetails();

    }

    @Embeddable
    static class TransferDetails {

        @ManyToOne(fetch = FetchType.LAZY) Team newTeam;

    }

    // hashCode() reads a field of the lazy association. The result is the same if the methods of both entities are generated
    // from all their fields.
    @Entity(name = "Goal")
    static class Goal {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Team team;

        @Override
        public boolean equals(Object other) {
            return other instanceof Goal && Objects.equals(id, ((Goal) other).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id, team.getName());
        }

    }

    @Entity(name = "Staff")
    @Inheritance(strategy = InheritanceType.JOINED)
    abstract static class Staff {

        @Id Long id;

        String name;

        String getName() { return name; }

    }

    @Entity(name = "Physio")
    static class Physio extends Staff { }

    @Entity(name = "Scout")
    static class Scout extends Staff { }

    @Entity(name = "Training")
    static class Training {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Staff organizer;

    }

    @Embeddable
    static class ShirtId implements Serializable {

        Long number;

        Long teamId;

        ShirtId() { }

        ShirtId(long number, long teamId) {
            this.number = number;
            this.teamId = teamId;
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof ShirtId
                && Objects.equals(number, ((ShirtId) other).number)
                && Objects.equals(teamId, ((ShirtId) other).teamId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(number, teamId);
        }

    }

    @Entity(name = "Shirt")
    static class Shirt {

        @EmbeddedId ShirtId id;

        String color;

        String getColor() { return color; }

    }

    @Entity(name = "ShirtSale")
    static class ShirtSale {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Shirt shirt;

    }

    // Hibernate 5 binds the id as an array of bytes
    @Entity(name = "Badge")
    static class Badge {

        @Id UUID id;

        String name;

        String getName() { return name; }

    }

    @Entity(name = "Member")
    static class Member {

        @Id Long id;

        @ManyToOne(fetch = FetchType.LAZY) Badge badge;

    }

    @Entity(name = "Tournament")
    static class Tournament {

        @Id Long id;

        @OneToMany(fetch = FetchType.EAGER) @JoinColumn(name = "tournament_id") List<Round> rounds = new ArrayList<>();

    }

    @Entity(name = "Round")
    static class Round {

        @Id Long id;

    }

    @Entity(name = "Sport")
    static class Sport {

        @Id Long id;

        @ElementCollection(fetch = FetchType.EAGER) Set<String> rules = new HashSet<>();

    }

    @Entity(name = "Booking")
    static class Booking {

        @Id Long id;

        // Hibernate has to execute a SELECT to know if the stadium exists: FetchType.LAZY is ignored
        @ManyToOne(fetch = FetchType.LAZY) @NotFound(action = NotFoundAction.IGNORE) Stadium stadium;

    }

    // Hibernate 5 needs a Serializable entity if the foreign key does not reference its primary key
    @Entity(name = "Kit")
    static class Kit implements Serializable {

        @Id Long id;

        @Column(unique = true) String reference;

    }

    @Entity(name = "KitOrder")
    static class KitOrder {

        @Id Long id;

        // Hibernate cannot create a proxy without the primary key: FetchType.LAZY is ignored
        @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "kit_reference", referencedColumnName = "reference") Kit kit;

    }

    @Entity(name = "Shop")
    static class Shop {

        @Id Long id;

        @OneToMany(cascade = CascadeType.ALL) @JoinColumn(name = "shop_id") @OrderBy("id") List<Shelf> shelves = new ArrayList<>();

    }

    @Entity(name = "Shelf")
    static class Shelf {

        @Id Long id;

        @OneToMany(cascade = CascadeType.ALL) @JoinColumn(name = "shelf_id") List<Item> items = new ArrayList<>();

    }

    @Entity(name = "Item")
    static class Item {

        @Id Long id;

    }

    @Entity(name = "Captain")
    @Cacheable
    @Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
    static class Captain {

        @Id Long id;

        // Not cacheable
        @OneToOne(mappedBy = "captain", fetch = FetchType.LAZY) Armband armband;

    }

    @Entity(name = "Armband")
    static class Armband {

        @Id Long id;

        @OneToOne(fetch = FetchType.LAZY) Captain captain;

    }

}
