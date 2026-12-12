/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

public class LongMemoryRepository implements LongRepository {

    private Long longValue;

    @Override
    public void save(long longToSave, String workingFolderPath, String fileName) {
        longValue = longToSave;
    }

    @Override
    public Long find(String workingFolderPath, String fileName) {
        return longValue;
    }

}
