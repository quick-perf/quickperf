/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SelectedTablesTest {

    @Test public void
    should_find_the_table_of_the_from_clause() {
        verifyTables("select t.name from team t where t.id=?", "team");
        verifyTables("SELECT\n\tname\nFROM\n\tTeam\nWHERE\n\tid = ?", "Team");
        verifyTables("select distinct * from team where id = ?", "team");
        verifyTables("select distinct 'a' from team where id = ?", "team");
        verifyTables("select t.name from only team t where t.id=?", "team");
    }

    @Test public void
    should_find_the_schema() {
        verifyTables("select name from app.team where id = ?", "app.team");
        verifyTables("select name from db..team where id = ?", "db..team");
    }

    @Test public void
    should_remove_the_quotes() {
        verifyTables("select \"t\".\"from\" from \"app\".\"team\" \"t\" where \"t\".\"id\"=?", "app.team");
        verifyTables("select `name` from `app`.`team` where `id` = ?", "app.team");
        verifyTables("select [from] from [app].[my team] where [id] = ?", "app.my team");
        verifyTables("select name from \"from\" where id = ?", "from");
    }

    @Test public void
    should_find_the_joined_tables() {
        verifyTables("select * from player p left join team t on t.id=p.team_id where p.id=?", "player", "team");
        verifyTables("select * from player p, team t where t.id=p.team_id and p.id=?", "player", "team");
        verifyTables("select * from player p join team t on t.id=coalesce(p.team_id, ?), stadium where p.id=?"
                   , "player", "team", "stadium");
        verifyTables("select * from club c left join (player p join team t on t.id=p.team_id) on c.id=t.club_id where c.id=?"
                   , "club", "player", "team");
        verifyTables("select * from (player p cross join team t) where p.id=?", "player", "team");
        verifyTables("select straight_join * from player p straight_join team t where p.id=?", "player", "team");
        verifyTables("select * from player p cross apply team", "player", "team");
        verifyTables("select * from player p use index for order by (i) join team t on t.id=p.team_id where p.id=?"
                   , "player", "team");
        verifyTables("select * from player p use index for join (i), team t where p.id=?", "player", "team");
    }

    @Test public void
    should_find_the_tables_of_the_subqueries() {
        verifyTables("select (select count(*) from player p where p.team_id=t.id) from team t where t.id=?"
                   , "player", "team");
        verifyTables("select * from (select id, name from team) t where t.id=?", "team");
        verifyTables("select * from team where id in (select team_id from player where id=?)", "team", "player");
        verifyTables("select * from team t join lateral (select * from player p where p.team_id=t.id limit ?) p on true"
                   , "team", "player");
        verifyTables("(select name from team where id=?) union (select name from club where id=?)", "team", "club");
        verifyTables("select name from team where id=? union all select name from club where id=?", "team", "club");
    }

    @Test public void
    should_not_find_the_columns_after_the_from_clause() {
        verifyTables("select * from team where (a, b) in ((?, ?)) and a=?", "team");
        verifyTables("select * from team where a=? order by a, b", "team");
        verifyTables("select a from team group by a, b having max(c)>?", "team");
        verifyTables("select * from team order by a, b", "team");
    }

    @Test public void
    should_not_find_the_columns_and_the_aliases() {
        verifyTables("select settings, s.settings from account as settings where settings=? group by settings, a order by b, c"
                   , "account");
        verifyTables("select extract(year from t.created), trim(both ' ' from t.name) from team t where t.id=?", "team");
        verifyTables("select * from team t where t.city is not distinct from ? and t.name in (?, ?)", "team");
        verifyTables("select t.from, t.join, t.select from team t where t.from = ? and t.where = ?", "team");
        verifyTables("select t.tags[1], array[a, b] from team t where t.id=?", "team");
        verifyTables("select array[(select max(p.id) from player p)] from team t where t.id=?", "player", "team");
    }

    @Test public void
    should_not_read_the_comments_and_the_literals() {
        verifyTables("/* select from book */ select ' from book, ''from book' -- from book\n from team where id = ?", "team");
        verifyTables("select * from /* from book */ team, -- book\n player where id = ?", "team", "player");
    }

    @Test public void
    should_read_a_literal_with_a_backslash() {
        verifyTables("select * from team where name like ? escape '\\' and id in (select team_id from player)", "team", "player");
        verifyTables("select * from team where name like ? escape '\\\\' and id in (select team_id from player)", "team", "player");
    }

    @Test public void
    should_find_nothing_if_the_end_of_a_literal_is_not_sure() {
        String player = " and id in (select team_id from player where id=?)";
        verifyTables("select * from team where name='it\\'s'" + player);
        verifyTables("select * from team where name='it\\'s'" + player + " and city='it\\'s'");
        verifyTables("select * from team # don't\n join player p on p.team_id=team.id where p.id=?");
        verifyTables("select 'not closed from team");
    }

    @Test public void
    should_find_the_functions_of_the_from_clause() {
        verifyTables("select * from team t join unnest(?, ?) u on u.id=t.id", "team", "unnest");
        verifyTables("select * from team t join (values (?, ?), (?, ?)) v(id, name) on v.id=t.id", "team");
    }

    @Test public void
    should_accept_a_select_without_table() {
        verifyTables("select ?");
        verifyTables("select )) from");
        verifyTables("");
    }

    private static void verifyTables(String select, String... tables) {
        assertThat(SelectedTables.of(select)).as(select).containsExactly(tables);
    }

}
