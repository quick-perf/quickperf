/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.QueryInfo;
import net.ttddyy.dsproxy.proxy.ParameterSetOperation;
import org.junit.Test;

import java.lang.reflect.Method;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.quickperf.sql.batch.SqlStatements.batch;
import static org.quickperf.sql.batch.SqlStatements.query;

public class ChangedRowsTest {

    @Test public void
    should_be_the_same_rows_if_only_the_new_values_are_different() {
        String update = "update Orders set status=? where id=?";
        assertSameRows(query(update, "PAID", 3), query(update, "SHIPPED", 3));
    }

    @Test public void
    should_be_other_rows_if_a_value_of_the_where_clause_is_different() {
        String update = "update Orders set status=? where id=?";
        assertOtherRows(query(update, "PAID", 3), query(update, "PAID", 4));
    }

    @Test public void
    should_compare_all_the_rows_of_a_batch() {
        String update = "update Orders set status=? where id=?";
        QueryInfo paidOrders = batch(update, new Object[] {"PAID", 3}, new Object[] {"PAID", 4});
        assertSameRows(paidOrders, batch(update, new Object[] {"SHIPPED", 3}, new Object[] {"SHIPPED", 4}));
        assertOtherRows(paidOrders, batch(update, new Object[] {"SHIPPED", 5}, new Object[] {"SHIPPED", 4}));
        assertOtherRows(paidOrders, query(update, "SHIPPED", 4));
    }

    @Test public void
    should_be_the_same_rows_if_a_batch_changes_them_in_another_order() {
        String update = "update Orders set status=? where id=?";
        QueryInfo paidOrders = batch(update, new Object[] {"PAID", 3}, new Object[] {"PAID", 4});
        assertSameRows(paidOrders, batch(update, new Object[] {"SHIPPED", 4}, new Object[] {"SHIPPED", 3}));
        // With Statement.addBatch(sql)
        QueryInfo order3 = query("update Orders set status='PAID' where id=3");
        QueryInfo order4 = query("update Orders set status='PAID' where id=4");
        assertThat(ChangedRows.of(Arrays.asList(order3, order4))).isEqualTo(ChangedRows.of(Arrays.asList(order4, order3)))
                                                                 .isNotEqualTo(ChangedRows.of(Arrays.asList(order3, order3)));
    }

    @Test public void
    should_be_other_rows_if_an_inlined_value_of_the_where_clause_is_different() {
        assertOtherRows(query("update Orders set status='PAID' where id=3"), query("update Orders set status='PAID' where id=4"));
    }

    @Test public void
    should_not_compare_a_column_that_the_update_also_sets() {
        String update = "update Orders set status=?, version=? where id=? and version=?";
        assertSameRows(query(update, "PAID", 1, 3, 0), query(update, "SHIPPED", 2, 3, 1));
        assertOtherRows(query(update, "PAID", 1, 3, 0), query(update, "PAID", 1, 4, 0));
    }

    @Test public void
    should_not_compare_a_column_that_the_update_also_sets_with_an_alias_quotes_or_parentheses() {
        String update = "update \"app\".\"Orders\" o1_0 set o1_0.\"VERSION\" = ? where (o1_0.id = ? and o1_0.version = ?)";
        assertSameRows(query(update, 1, 3, 0), query(update, 2, 3, 1));
        assertOtherRows(query(update, 1, 3, 0), query(update, 1, 4, 0));
    }

    @Test public void
    should_not_compare_a_column_that_the_update_also_sets_whatever_the_operator() {
        String notShipped = "update Orders set status=? where id=? and status<>?";
        assertSameRows(query(notShipped, "PAID", 3, "PAID"), query(notShipped, "SHIPPED", 3, "SHIPPED"));
        assertOtherRows(query(notShipped, "PAID", 3, "PAID"), query(notShipped, "PAID", 4, "PAID"));
        String allowedStates = "update Orders set status=? where id=? and status not in (?, ?)";
        assertSameRows(query(allowedStates, "PAID", 3, "PAID", "SHIPPED"), query(allowedStates, "SHIPPED", 3, "NEW", "SHIPPED"));
        String expectedStates = "update Orders set status=? where (status in (?, ?) and id=?)";
        assertSameRows(query(expectedStates, "PAID", "NEW", "PAID", 3), query(expectedStates, "SHIPPED", "PAID", "SHIPPED", 3));
        String likeATitle = "update Book set title=? where title like ? and available=?";
        assertOtherRows(query(likeATitle, "Dune", "D%", true), query(likeATitle, "Dune", "E%", true));
    }

    @Test public void
    should_not_compare_a_column_that_the_update_also_sets_in_an_alternative() {
        // As the lock of Spring Integration does
        String lock = "update INT_LOCK set CLIENT_ID=?, CREATED_DATE=? where LOCK_KEY=? and (CLIENT_ID=? or CREATED_DATE<?)";
        assertSameRows(query(lock, "me", 20, "key", "me", 10), query(lock, "me", 25, "key", "me", 15));
        assertOtherRows(query(lock, "me", 20, "key", "me", 10), query(lock, "me", 20, "other key", "me", 10));
        String twoOrders = "update Orders set status=?, version=version+1 where (id=? and version=?) or (id=? and version=?)";
        assertSameRows(query(twoOrders, "PAID", 3, 0, 4, 0), query(twoOrders, "SHIPPED", 3, 1, 4, 1));
        assertOtherRows(query(twoOrders, "PAID", 3, 0, 4, 0), query(twoOrders, "PAID", 3, 0, 5, 0));
    }

    @Test public void
    should_compare_the_columns_that_the_update_also_sets_when_the_where_clause_has_no_other_column() {
        String removeTheBooks = "update Book set author_id=null where author_id=?";
        assertOtherRows(query(removeTheBooks, 1), query(removeTheBooks, 2));
        String setTheId = "update \"BOOK\" set \"ID\" = ?, \"TITLE\" = ? where \"ID\" = cast(? as int)";
        assertOtherRows(query(setTheId, 1, "Dune", 1), query(setTheId, 2, "Dune", 2));
    }

    @Test public void
    should_compare_a_column_of_an_alternative_or_of_a_subselect() {
        String alternative = "update Book set title=? where title=? or id=?";
        assertOtherRows(query(alternative, "Dune", "Dune", 1), query(alternative, "Dune", "Dune", 2));
        String alternativeAmongOthers = "update Book set title=? where (title=? or id=?) and available=?";
        assertOtherRows(query(alternativeAmongOthers, "Dune", "Dune", 1, true), query(alternativeAmongOthers, "Dune", "Dune", 2, true));
        String subselect = "update Book set status=? where author_id in "
                         + "(select a.id from Author a where a.active=? and a.status=?)";
        assertOtherRows(query(subselect, "NEW", true, "A"), query(subselect, "NEW", true, "B"));
    }

    @Test public void
    should_compare_a_column_that_the_update_only_reads() {
        String update = "update Orders set total=(select sum(l.price) from Line l where l.id = ?)"
                      + ", status=case when id = ? then 'PAID' else 'id = 1, id = 2' end where id=?";
        assertSameRows(query(update, 1, 1, 3), query(update, 2, 2, 3));
        assertOtherRows(query(update, 1, 1, 3), query(update, 1, 1, 4));
        String functionOfAColumn = "update Book set first=coalesce(?, id=1) where id=? and available=?";
        assertOtherRows(query(functionOfAColumn, null, 1, true), query(functionOfAColumn, null, 2, true));
    }

    @Test public void
    should_be_the_same_rows_for_a_delete_sent_page_by_page() {
        String delete = "delete from Log where id in (select id from Log where level=? limit 1000)";
        assertSameRows(query(delete, "INFO"), query(delete, "INFO"));
        assertOtherRows(query(delete, "INFO"), query(delete, "DEBUG"));
    }

    @Test public void
    should_be_the_same_rows_without_a_where_clause() {
        assertSameRows(query("update Book set title=?", "A title"), query("update Book set title=?", "Another title"));
    }

    @Test public void
    should_not_take_a_column_or_a_text_for_the_where_clause() {
        String update = "update Person set whereabouts=?, somewhere='where id = 1' where id=?";
        assertSameRows(query(update, "Arrakis", 3), query(update, "Caladan", 3));
        assertOtherRows(query(update, "Arrakis", 3), query(update, "Arrakis", 4));
    }

    @Test public void
    should_not_take_the_question_mark_of_a_text_or_of_a_comment_for_a_parameter() {
        String update = "/* why? */ update Book set title='Who?' where id=?";
        assertOtherRows(query(update, 1), query(update, 2));
    }

    @Test public void
    should_compare_the_content_of_an_id_stored_as_bytes() {
        String update = "update Orders set status=? where id=?";
        assertSameRows(query(update, "PAID", new byte[] {1, 2}), query(update, "SHIPPED", new byte[] {1, 2}));
        assertOtherRows(query(update, "PAID", new byte[] {1, 2}), query(update, "PAID", new byte[] {1, 3}));
    }

    @Test public void
    should_not_compare_the_calendar_of_a_date() throws Exception {
        // As Hibernate does with hibernate.jdbc.time_zone: each Calendar holds the current time
        String delete = "delete from Log where day < ?";
        assertSameRows(queryWithACalendar(delete, 5, 1000), queryWithACalendar(delete, 5, 2000));
        assertOtherRows(queryWithACalendar(delete, 5, 1000), queryWithACalendar(delete, 6, 1000));
    }

    private static QueryInfo queryWithACalendar(String sql, long date, long currentTime) throws Exception {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(currentTime);
        Method setTimestamp = PreparedStatement.class.getMethod("setTimestamp", int.class, Timestamp.class, Calendar.class);
        ParameterSetOperation parameter =
                new ParameterSetOperation(setTimestamp, new Object[] {1, new Timestamp(date), calendar});
        QueryInfo query = new QueryInfo(sql);
        query.setParametersList(Collections.singletonList(Collections.singletonList(parameter)));
        return query;
    }

    @Test public void
    should_not_take_the_digits_of_a_text_for_the_number_of_a_parameter() {
        assertOtherRows(query("update Page set hits=1 where url='/a?20240115123456'")
                      , query("update Page set hits=1 where url='/b?20240115123456'"));
    }

    @Test public void
    should_find_the_where_clause_after_a_quote_escaped_with_a_backslash() {
        // On MySQL
        assertOtherRows(query("update Author set name='O\\'Brien' where id=1"), query("update Author set name='O\\'Brien' where id=2"));
    }

    @Test public void
    should_not_take_the_operators_of_postgresql_for_parameters() {
        String update = "update Book set title=? where tags ?? 'new' and id=?";
        assertSameRows(query(update, "Dune", 1), query(update, "Hyperion", 1));
        assertOtherRows(query(update, "Dune", 1), query(update, "Dune", 2));
        String operatorBeforeTheWhereClause = "update Book set fresh=tags ?? 'new' where id=?";
        assertOtherRows(query(operatorBeforeTheWhereClause, 1), query(operatorBeforeTheWhereClause, 2));
    }

    @Test public void
    should_not_convert_the_values_that_are_not_in_the_where_clause() {
        Object largeDocument = new Object() {
            @Override
            public String toString() {
                throw new IllegalStateException("The document should not be converted");
            }
        };
        String update = "update Document set content=? where id=?";
        assertSameRows(query(update, largeDocument, 1), query(update, largeDocument, 1));
    }

    private static void assertSameRows(QueryInfo first, QueryInfo second) {
        assertThat(ChangedRows.of(first)).isEqualTo(ChangedRows.of(second));
    }

    private static void assertOtherRows(QueryInfo first, QueryInfo second) {
        assertThat(ChangedRows.of(first)).isNotEqualTo(ChangedRows.of(second));
    }

}
