/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.nplusone;

import org.hibernate.boot.spi.SessionFactoryOptions;
import org.hibernate.cache.cfg.spi.DomainDataRegionBuildingContext;
import org.hibernate.cache.cfg.spi.DomainDataRegionConfig;
import org.hibernate.cache.spi.support.DomainDataStorageAccess;
import org.hibernate.cache.spi.support.RegionFactoryTemplate;
import org.hibernate.cache.spi.support.StorageAccess;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.engine.spi.SharedSessionContractImplementor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A second-level cache keeping its regions in maps. The regions belong to the <code>SessionFactory</code>, so that the
 * tests executed in parallel do not share cached entities, unlike with a cache manager shared by the whole JVM.
 */
public class InMemoryRegionFactory extends RegionFactoryTemplate {

    @Override
    protected DomainDataStorageAccess createDomainDataStorageAccess(DomainDataRegionConfig regionConfig
                                                                  , DomainDataRegionBuildingContext buildingContext) {
        return new MapStorageAccess();
    }

    @Override
    protected StorageAccess createQueryResultsRegionStorageAccess(String regionName
                                                                , SessionFactoryImplementor sessionFactory) {
        return new MapStorageAccess();
    }

    @Override
    protected StorageAccess createTimestampsRegionStorageAccess(String regionName
                                                              , SessionFactoryImplementor sessionFactory) {
        return new MapStorageAccess();
    }

    @Override
    @SuppressWarnings("rawtypes")
    protected void prepareForUse(SessionFactoryOptions settings, Map configValues) { }

    @Override
    protected void releaseFromUse() { }

    private static class MapStorageAccess implements DomainDataStorageAccess {

        private final Map<Object, Object> valueByKey = new ConcurrentHashMap<>();

        @Override
        public boolean contains(Object key) {
            return valueByKey.containsKey(key);
        }

        @Override
        public Object getFromCache(Object key, SharedSessionContractImplementor session) {
            return valueByKey.get(key);
        }

        @Override
        public void putIntoCache(Object key, Object value, SharedSessionContractImplementor session) {
            valueByKey.put(key, value);
        }

        @Override
        public void evictData(Object key) {
            valueByKey.remove(key);
        }

        @Override
        public void evictData() {
            valueByKey.clear();
        }

        @Override
        public void release() {
            valueByKey.clear();
        }

    }

}
