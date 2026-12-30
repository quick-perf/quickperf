/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.select.analysis;

import org.junit.Test;
import org.quickperf.sql.IgnoredTables;

import static org.assertj.core.api.Assertions.assertThat;

public class IgnoredTablesTest {

    @Test public void
    should_ignore_the_case_and_the_quotes_of_the_statement() {
        assertThat(isIgnored("select * from settings where id=?", "SETTINGS")).isTrue();
        assertThat(isIgnored("select * from SETTINGS where id=?", "settings")).isTrue();
        assertThat(isIgnored("select * from \"Settings\" where id=?", "settings")).isTrue();
        assertThat(isIgnored("select * from `Settings` where id=?", "SETTINGS")).isTrue();
        assertThat(isIgnored("select * from [my settings] where id=?", "MY SETTINGS")).isTrue();
    }

    @Test public void
    should_compare_the_whole_name() {
        assertThat(isIgnored("select * from team_member where team=?", "TEAM")).isFalse();
        assertThat(isIgnored("select * from my_team where team_id=?", "TEAM")).isFalse();
        assertThat(isIgnored("select team from player team where team.id=?", "TEAM")).isFalse();
        assertThat(isIgnored("select * from team.player where id=?", "TEAM")).isFalse();
    }

    @Test public void
    should_compare_the_schema_if_there_is_one() {
        assertThat(isIgnored("select * from app.settings where id=?", "SETTINGS")).isTrue();
        assertThat(isIgnored("select * from \"app\".\"settings\" where id=?", "APP.SETTINGS")).isTrue();
        assertThat(isIgnored("select * from db.app.settings where id=?", "app.settings")).isTrue();
        assertThat(isIgnored("select * from other.settings where id=?", "app.settings")).isFalse();
        assertThat(isIgnored("select * from settings where id=?", "app.settings")).isFalse();
    }

    @Test public void
    should_ignore_a_select_only_if_all_its_tables_are_ignored() {
        String select = "select * from settings s join tenant t on t.id=s.tenant_id"
                      + " where s.id in (select settings_id from audit where id=?)";
        assertThat(isIgnored(select, "settings")).isFalse();
        assertThat(isIgnored(select, "settings", "tenant")).isFalse();
        assertThat(isIgnored(select, "settings", "tenant", "audit")).isTrue();
    }

    @Test public void
    should_not_ignore_a_select_without_table() {
        assertThat(isIgnored("select ?", "settings")).isFalse();
        assertThat(isIgnored("select ?", "")).isFalse();
    }

    private static boolean isIgnored(String select, String... ignoredTables) {
        return new IgnoredTables(ignoredTables).containAll(SelectedTables.of(select));
    }

}
