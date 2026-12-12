/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import org.junit.Test;
import org.junit.experimental.results.PrintableResult;
import org.junit.runner.RunWith;
import org.quickperf.junit4.QuickPerfJUnitRunner;
import org.quickperf.sql.annotation.ExpectUpdate;

import javax.persistence.EntityManager;
import javax.persistence.Query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.experimental.results.PrintableResult.testResult;

public class ExpectUpdateTest {

    @RunWith(QuickPerfJUnitRunner.class)
    public static class SqlUpdate extends SqlTestBase {

        @ExpectUpdate(5)
        @Test
        public void execute_one_update_but_five_expected() {

            EntityManager em = emf.createEntityManager();

            em.getTransaction().begin();

            String sql =   " UPDATE book"
                         + " SET isbn ='978-0134685991'"
                         + " WHERE id = 1";
            Query query = em.createNativeQuery(sql);

            query.executeUpdate();

            em.getTransaction().commit();

        }

    }

    @Test public void
    should_fail_if_the_number_of_update_statements_is_not_equal_to_the_number_expected() {

        // GIVEN
        Class<?> testClass = SqlUpdate.class;

        // WHEN
        PrintableResult printableResult = testResult(testClass);

        // THEN
        assertThat(printableResult.failureCount()).isOne();

        assertThat(printableResult.toString())
                .contains("Expected number of UPDATE statements <5> but is <1>")
                .contains("UPDATE")
                .contains("book")
                .contains("SET")
                .contains("isbn");

    }

}
