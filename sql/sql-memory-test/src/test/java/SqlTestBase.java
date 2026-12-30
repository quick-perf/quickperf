/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.hibernate.internal.SessionImpl;
import org.hibernate.jpa.HibernatePersistenceProvider;
import org.junit.After;
import org.junit.Before;
import org.quickperf.sql.Book;
import org.quickperf.sql.config.MemoryDataSourceBuilder;
import org.quickperf.sql.config.MemoryDatabaseHibernateDialect;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.spi.PersistenceProvider;
import javax.persistence.spi.PersistenceUnitInfo;
import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Properties;
import java.util.function.Consumer;

import static org.quickperf.sql.config.HibernateConfigBuilder.anHibernateConfig;
import static org.quickperf.sql.config.PersistenceUnitInfoBuilder.aPersistenceUnitInfo;
import static org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder.aDataSourceBuilder;

public class SqlTestBase {

    protected EntityManagerFactory emf;

    @After
    public void after() {
        if (emf != null) {
            emf.close();
        }
    }

    @Before
    public void before() {
        PersistenceProvider persistenceProvider = new HibernatePersistenceProvider();
        PersistenceUnitInfo info = buildPersistenceUnitInfo();
        emf = persistenceProvider.createContainerEntityManagerFactory(info, new HashMap<>());
    }

    private PersistenceUnitInfo buildPersistenceUnitInfo() {
        DataSource baseDataSource = MemoryDataSourceBuilder.aDataSource().build();
        ProxyDataSource proxyDataSource = aDataSourceBuilder().buildProxy(baseDataSource);
        Properties hibernateProperties = getHibernateProperties();
        return aPersistenceUnitInfo().build(proxyDataSource
                                          , hibernateProperties
                                          , getPersistentClasses());
    }

    Class<?>[] getPersistentClasses() {
        return new Class<?>[] {Book.class};
    }

    Properties getHibernateProperties() {
        String hibernateDialect = MemoryDatabaseHibernateDialect.INSTANCE.getHibernateDialect();
        return anHibernateConfig().build(hibernateDialect);
    }

    void executeInATransaction(Consumer<EntityManager> toExecuteInATransaction) {
        EntityManager entityManager = emf.createEntityManager();
        EntityTransaction transaction = entityManager.getTransaction();
        transaction.begin();
        toExecuteInATransaction.accept(entityManager);
        transaction.commit();
    }

    Connection getConnection() {
        EntityManager em = emf.createEntityManager();
        SessionImpl session = (SessionImpl) em.getDelegate();
        return session.connection();
    }

}
