/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class LongFileRepository implements LongRepository {

    private final ObjectInputStreamBuilder objectInputStreamBuilder = ObjectInputStreamBuilder.INSTANCE;

    private final ObjectOutputStreamBuilder objectOutputStreamBuilder = ObjectOutputStreamBuilder.INSTANCE;

    @Override
    public void save(long longToSave, String workingFolderPath, String fileName) {
        try(ObjectOutputStream objectOutputStream = objectOutputStreamBuilder
                                                   .build(workingFolderPath, fileName)) {
            objectOutputStream.writeLong(longToSave);
            objectOutputStream.flush();
        } catch (IOException ioe) {
            throw new IllegalStateException("Unable to save " + "", ioe);
        }
    }

    @Override
    public Long find(String workingFolderPath, String fileName) {
        return retrieveLongValueFromFile(workingFolderPath, fileName);
    }

    private Long retrieveLongValueFromFile(String workingFolderPath, String fileName) {
        try(ObjectInputStream objectInputStream = objectInputStreamBuilder
                                                 .buildObjectInputStream(workingFolderPath, fileName)) {
            return objectInputStream.readLong();
        } catch (IOException ioe) {
            throw new IllegalStateException("Unable to deserialize.", ioe);
        }
    }

}
