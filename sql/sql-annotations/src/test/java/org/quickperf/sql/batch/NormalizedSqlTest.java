/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class NormalizedSqlTest {

    @Test public void
    should_give_the_same_text_to_statements_with_different_values() {
        assertThat(NormalizedSql.of("insert into Book (id, title, price) values (1, 'Dune', 9.99)"))
                .isEqualTo(NormalizedSql.of("insert into Book (id, title, price) values (12, 'Foundation', 12)"))
                .isEqualTo("insert into Book (id, title, price) values (?, ?, ?)");
    }

    @Test public void
    should_give_the_same_text_to_statements_with_numbers_written_in_different_ways() {
        assertThat(NormalizedSql.of("insert into Point values (1, -5, 1.1E7, cast(-1E-3 as double), 0x1A2B)"))
                .isEqualTo("insert into Point values (?, ?, ?, cast(? as double), ?)");
        assertThat(NormalizedSql.of("update Point set x=x-1, y=-2 where id in (-1, 2)"))
                .isEqualTo("update Point set x=x-?, y=? where id in (?...)");
        assertThat(NormalizedSql.of("delete from Point where x in (?, -?)")).isEqualTo("delete from Point where x in (?...)");
    }

    @Test public void
    should_give_the_same_text_to_statements_with_a_null_or_a_boolean_among_their_values() {
        assertThat(NormalizedSql.of("insert into Book (id, isbn, available) values (1, null, true)"))
                .isEqualTo(NormalizedSql.of("insert into Book (id, isbn, available) values (2, '978', false)"))
                .isEqualTo("insert into Book (id, isbn, available) values (?, ?, ?)");
        assertThat(NormalizedSql.of("insert into Book (isbn, title, available) values (null /* no isbn */, 'Dune', true -- yes\n)"))
                .isEqualTo("insert into Book (isbn, title, available) values (? , ?, ? )");
        assertThat(NormalizedSql.of("update Book set isbn=null, available=true where author_id is null"))
                .isEqualTo("update Book set isbn=null, available=true where author_id is null");
    }

    @Test public void
    should_read_a_doubled_quote_as_a_part_of_the_value() {
        assertThat(NormalizedSql.of("insert into Author (name) values ('O''Brien')"))
                .isEqualTo("insert into Author (name) values (?)");
    }

    @Test public void
    should_not_replace_a_number_in_a_name() {
        assertThat(NormalizedSql.of("update Book2 b1_0 set b1_0.line1=? where \"Table 1\".id=?"))
                .isEqualTo("update Book2 b1_0 set b1_0.line1=? where \"Table 1\".id=?");
    }

    @Test public void
    should_give_the_same_text_to_statements_with_different_comments() {
        assertThat(NormalizedSql.of("/* request 1 */ delete /* it's old */ from Book -- one book\n where id=?"))
                .isEqualTo(NormalizedSql.of("/* request 2 */ delete from Book where id=?"))
                .isEqualTo("delete from Book where id=?");
    }

    @Test public void
    should_not_read_the_text_between_quotes_as_a_comment() {
        assertThat(NormalizedSql.of("insert into Book (title, isbn) values ('Dune -- part 1 /*', '*/ 978')"))
                .isEqualTo("insert into Book (title, isbn) values (?, ?)");
    }

    @Test public void
    should_give_the_same_text_to_statements_with_in_lists_of_different_sizes() {
        assertThat(NormalizedSql.of("update Book set available=? where id in (?,?,?)"))
                .isEqualTo(NormalizedSql.of("update Book set available=? where id in (?, ?)"))
                .isEqualTo(NormalizedSql.of("update Book set available=? where id IN(1, 2, 3, 4)"));
        assertThat(NormalizedSql.of("delete from Line where (order_id, number) in ((?, ?), (?, ?))"))
                .isEqualTo(NormalizedSql.of("delete from Line where (order_id, number) in ((?,?))"))
                .isEqualTo("delete from Line where (order_id, number) in (?...)");
        assertThat(NormalizedSql.of("delete from Book where (title=? or id in (?, ?)) and author_id in (select id from Author where age in (?))"))
                .isEqualTo("delete from Book where (title=? or id in (?...)) and author_id in (select id from Author where age in (?...))");
    }

    @Test public void
    should_keep_the_values_but_not_the_size_of_the_in_lists() {
        assertThat(NormalizedSql.withValues("insert into Payment /* card */ (amount, DTYPE)  values (?, 'CardPayment')"))
                .isEqualTo("insert into Payment (amount, DTYPE) values (?, 'CardPayment')");
        assertThat(NormalizedSql.withValues("insert into Point (x, y) values (?, -5)"))
                .isEqualTo("insert into Point (x, y) values (?, -5)");
        assertThat(NormalizedSql.withValues("insert into Archive select id, 'old' from Book where id in (?, ?)"))
                .isEqualTo(NormalizedSql.withValues("insert into Archive select id, 'old' from Book where id in (?, ?, ?)"))
                .isEqualTo("insert into Archive select id, 'old' from Book where id in (?...)");
    }

    @Test public void
    should_read_an_in_list_of_30_000_ids() {

        // GIVEN
        StringBuilder boundIds = new StringBuilder("?");
        StringBuilder inlinedIds = new StringBuilder("'id-0'");
        StringBuilder compositeIds = new StringBuilder("(?, ?)");
        for (int i = 1; i < 30_000; i++) {
            boundIds.append(",?");
            inlinedIds.append(", 'id-").append(i).append("'");
            compositeIds.append(", (?, ?)");
        }

        // THEN
        assertThat(NormalizedSql.of("delete from Book where id in (" + boundIds + ")"))
                .isEqualTo(NormalizedSql.of("delete from Book where id in (" + inlinedIds + ")"))
                .isEqualTo(NormalizedSql.of("delete from Book where id in (" + compositeIds + ")"))
                .isEqualTo("delete from Book where id in (?...)");

    }

    @Test public void
    should_read_a_long_text_with_many_doubled_quotes() {

        // GIVEN
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 30_000; i++) {
            text.append("it''s ");
        }

        // THEN
        assertThat(NormalizedSql.of("insert into Book (summary) values ('" + text + "')"))
                .isEqualTo("insert into Book (summary) values (?)");

    }

}
