/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.heap;

import org.junit.Test;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;

public class HeapDumperTest {

    @Test public void
    should_dump_heap() {

        Path targetDirectory = Paths.get("target");
        String targetPath = targetDirectory.toFile().getAbsolutePath();

        String heapDumpPath = targetPath + File.separator + "heap-dump-test.hprof";
        File heapDumpFile = new File(heapDumpPath);
        if(heapDumpFile.exists()) {
            heapDumpFile.delete();
        }

        HeapDumper.dumpHeap(heapDumpPath);

        assertThat(heapDumpFile).exists();

    }

}