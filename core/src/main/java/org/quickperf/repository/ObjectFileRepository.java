/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.repository;

import org.quickperf.WorkingFolder;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ObjectFileRepository {

    public static final ObjectFileRepository INSTANCE = new ObjectFileRepository();

    private final ObjectInputStreamBuilder objectInputStreamBuilder = ObjectInputStreamBuilder.INSTANCE;

    private final ObjectOutputStreamBuilder objectOutputStreamBuilder = ObjectOutputStreamBuilder.INSTANCE;

    public static ObjectFileRepository getInstance() {
        return INSTANCE;
    }

    public void save(WorkingFolder workingFolder, String fileName, Object object) {
        save(workingFolder.getPath(), fileName, object);
    }

    public void save(String workingFolderPath, String fileName, Object object) {
        try(ObjectOutputStream objectOutputStream = objectOutputStreamBuilder
                                                   .build(workingFolderPath, fileName)) {
            objectOutputStream.writeObject(object);
            objectOutputStream.flush();
        } catch (IOException e) {
            throw buildSerializationException(e);
        }
    }

    private IllegalStateException buildSerializationException(Exception e) {
        return new IllegalStateException("Unable to save failures.", e);
    }

    public Object find(String workingFolderPath, String fileName) {
        try(ObjectInputStream ois = objectInputStreamBuilder
                                   .buildObjectInputStream(workingFolderPath, fileName)) {
            return ois.readObject();
        } catch (IOException|ClassNotFoundException e) {
            throw buildDeserializationException(e);
        }
    }

    private IllegalStateException buildDeserializationException(Exception e) {
        return new IllegalStateException("Unable to deserialize failures.", e);
    }

}
