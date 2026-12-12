/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.jvm.heap;

import com.sun.management.HotSpotDiagnosticMXBean;

import javax.management.MBeanServer;
import java.io.IOException;
import java.lang.management.ManagementFactory;

/**
 * Allows you to dump the heap.
 */
public class HeapDumper {

    private HeapDumper() { }

    /**
     * Dumps the heap.
     * @param fileName
     *        Heap dump file name
     */
    public static void dumpHeap(String fileName) {
        dumpHeap(false, fileName);
    }

    /**
     * Dumps the heap by only keeping the live objects in memory.
     * @param fileName
     *        Heap dump file name
     */
    public static void dumpHeapWithOnlyLiveObjects(String fileName) {
        dumpHeap(true, fileName);
    }

    private static void dumpHeap(boolean live, String heapDumpFilePath) {
        MBeanServer mBeanServer = ManagementFactory.getPlatformMBeanServer();

        HotSpotDiagnosticMXBean hotSpotDiagnosticMXBean;
        try {
            hotSpotDiagnosticMXBean =
                    ManagementFactory.newPlatformMXBeanProxy(mBeanServer,
                            "com.sun.management:type=HotSpotDiagnostic", HotSpotDiagnosticMXBean.class);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        try {
            hotSpotDiagnosticMXBean.dumpHeap(heapDumpFilePath, live);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }

        System.out.println();

        String pointingRight = "\uD83D\uDC49";
        System.out.println("[QUICK PERF] Heap dump file " + (live ? "(live=true) " : "")
                         + System.lineSeparator()
                         + pointingRight + " " + heapDumpFilePath);

    }

}
