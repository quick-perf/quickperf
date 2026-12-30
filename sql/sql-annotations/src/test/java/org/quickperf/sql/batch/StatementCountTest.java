/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.batch;

import net.ttddyy.dsproxy.QueryType;
import org.junit.Test;
import org.quickperf.sql.framework.ClassPath;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class StatementCountTest {

    private static final boolean IN_A_ROW = true;

    private static final boolean WITH_OTHER_STATEMENTS_BETWEEN = false;

    private final ClassPath classPath = mock(ClassPath.class);

    @Test public void
    should_advise_the_methods_of_a_jpa_repository_only_if_the_test_can_use_one() {

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush() or a transaction for each row?");

        // GIVEN
        when(classPath.containsJpaRepository()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush(), a saveAndFlush() or a transaction for each row?"
                               , "saveAll() can group these INSERTs.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush(), a saveAndFlush() or a transaction for each row?");

    }

    @Test public void
    should_advise_the_methods_of_panache_but_not_with_the_spring_data_jpa_extension_of_quarkus() {

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        when(classPath.containsPanache()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush(), a persistAndFlush() or a transaction for each row?"
                               , "persist(Iterable) can group these INSERTs.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush(), a persistAndFlush() or a transaction for each row?");

        // GIVEN
        // The extension brings Panache
        when(classPath.containsJpaRepository()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush(), a saveAndFlush() or a transaction for each row?"
                               , "saveAll() can group these INSERTs.");

    }

    @Test public void
    should_advise_the_property_of_quarkus_with_other_statements_between() {

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);
        when(classPath.containsQuarkusCore()).thenReturn(true);
        // The names of the jars of the Spring Data JPA extension of Quarkus
        when(classPath.containsSpringDataJpa()).thenReturn(true);
        when(classPath.containsSpringBoot()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between."
                               , "quarkus.hibernate-orm.unsupported-properties.\"hibernate.order_inserts\"=true"
                               + " can group these INSERTs, without a flush() for each row.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "Is there a flush() for each row?");
        assertThat(batchesOfOneRow(QueryType.DELETE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "One statement could delete all the rows.");

    }

    @Test public void
    should_advise_the_properties_of_spring_boot_with_other_statements_between() {

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);
        when(classPath.containsSpringDataJpa()).thenReturn(true);
        when(classPath.containsSpringBoot()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between."
                               , "spring.jpa.properties.hibernate.order_inserts=true can group these INSERTs, without a flush() for each row."
                               , "For the rows of a collection, such as a @ManyToMany, it is spring.jpa.properties.hibernate.order_updates=true.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between."
                               , "spring.jpa.properties.hibernate.order_updates=true can group these UPDATEs, without a flush() for each row.");

    }

    @Test public void
    should_advise_the_property_of_hibernate_that_groups_the_batches_of_one_row_with_other_statements_between() {

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);

        // THEN
        assertThat(batchesOfOneRow(QueryType.INSERT, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between."
                               , "hibernate.order_inserts can group these INSERTs, without a flush() for each row."
                               , "For the rows of a collection, such as a @ManyToMany, it is hibernate.order_updates.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between."
                               , "hibernate.order_updates can group these UPDATEs, without a flush() for each row.");
        assertThat(batchesOfOneRow(QueryType.DELETE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "One statement could delete all the rows.");

    }

    @Test public void
    should_ask_for_an_identity_id_only_with_hibernate() {

        // GIVEN
        StatementCount notBatched = notBatched(QueryType.INSERT);

        // THEN
        assertThat(notBatched.getHints(classPath)).containsExactly("Is it in a loop? A JDBC batch can group these INSERTs.");

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);

        // THEN
        assertThat(notBatched.getHints(classPath)).containsExactly("Is it in a loop? Does the entity have an IDENTITY id?");

    }

    @Test public void
    should_advise_save_all_of_a_jdbc_repository_but_not_with_hibernate() {

        // GIVEN
        when(classPath.containsJdbcRepository()).thenReturn(true);

        // THEN
        assertThat(notBatched(QueryType.INSERT).getHints(classPath))
                .containsExactly("Is it in a loop? saveAll() or a JDBC batch can group these INSERTs.");
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a saveAll() or an executeBatch() for each row?");
        // saveAll() of Spring Data JDBC sends the UPDATEs one by one
        assertThat(notBatched(QueryType.UPDATE).getHints(classPath))
                .containsExactly("Is it in a loop? One statement could change all the rows.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there an executeBatch() for each row?");

        // GIVEN
        when(classPath.containsHibernate()).thenReturn(true);

        // THEN
        assertThat(notBatched(QueryType.INSERT).getHints(classPath))
                .containsExactly("Is it in a loop? Does the entity have an IDENTITY id?");
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there a flush() or a transaction for each row?");

    }

    @Test public void
    should_name_no_framework_without_a_framework() {
        assertThat(batchesOfOneRow(QueryType.INSERT, IN_A_ROW).getHints(classPath))
                .containsExactly("Is there an executeBatch() for each row?");
        assertThat(batchesOfOneRow(QueryType.INSERT, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "One JDBC batch for each statement can group the rows.");
        assertThat(batchesOfOneRow(QueryType.UPDATE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "One JDBC batch for each statement can group the rows.");
        assertThat(batchesOfOneRow(QueryType.DELETE, WITH_OTHER_STATEMENTS_BETWEEN).getHints(classPath))
                .containsExactly("Other statements come between.", "One statement could delete all the rows.");
    }

    private static StatementCount notBatched(QueryType type) {
        boolean batched = false;
        return new StatementCount("a statement", type, 2, batched, IN_A_ROW);
    }

    private static StatementCount batchesOfOneRow(QueryType type, boolean inARow) {
        boolean batched = true;
        return new StatementCount("a statement", type, 2, batched, inARow);
    }

}
