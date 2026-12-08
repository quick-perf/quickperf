/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.sql.connection.stack;

/**
 * Removes the elements of the test framework from the stack traces of a <code>@QuarkusTest</code> test.
 * <p>
 * The JUnit extension of <code>@QuarkusTest</code> calls the test method itself, by reflection, on the test instance
 * created by the class loader of the application, and skips the invocation of JUnit: the stack trace does not contain
 * the element {@link JUnit5StackTraceFilter} looks for. Without this filter, dozens of elements of the extension, of
 * JUnit and of the build tool follow the test method.
 * <p>
 * Like {@link JUnit5StackTraceFilter}, it keeps the elements up to the method called by the extension: the test
 * method, or a lifecycle method such as a <code>@BeforeEach</code> method. It keeps all the elements of a stack trace
 * without an element of the extension, such as the one of a thread of the HTTP server of Quarkus.
 */
public class QuarkusTestStackTraceFilter implements StackTraceFilter {

    public static final QuarkusTestStackTraceFilter INSTANCE = new QuarkusTestStackTraceFilter();

    // Matched by name: QuickPerf does not depend on Quarkus. The same class calls the test method from Quarkus 3.8 to
    // Quarkus 4.0, whose JUnit artifact is quarkus-junit5, then quarkus-junit.
    static final String QUARKUS_TEST_EXTENSION = "io.quarkus.test.junit.QuarkusTestExtension";

    private QuarkusTestStackTraceFilter() { }

    @Override
    public PositionsFiltering filter(StackTraceElement[] stackElements) {
        int zeroPos = 0;
        int quarkusTestExtensionPos = extractQuarkusTestExtensionPos(stackElements);
        int lastPos = extractLastPosBeforeReflectiveCall(stackElements, quarkusTestExtensionPos);
        return new PositionsFiltering(zeroPos, lastPos);
    }

    // The first element of the extension from the top of the stack: the one calling the test method
    private int extractQuarkusTestExtensionPos(StackTraceElement[] stackElements) {
        for (int pos = 0; pos < stackElements.length; pos++) {
            if (QUARKUS_TEST_EXTENSION.equals(stackElements[pos].getClassName())) {
                return pos;
            }
        }
        return -1;
    }

    private int extractLastPosBeforeReflectiveCall(StackTraceElement[] stackElements, int quarkusTestExtensionPos) {
        for (int pos = quarkusTestExtensionPos - 1; pos >= 0; pos--) {
            if (!isAnElementOfAReflectiveCall(stackElements[pos])) {
                return pos;
            }
        }
        return stackElements.length;
    }

    private static boolean isAnElementOfAReflectiveCall(StackTraceElement stackElement) {
        String className = stackElement.getClassName();
        return className.startsWith("java.lang.reflect.")
            || className.startsWith("jdk.internal.reflect.")
            || className.startsWith("sun.reflect.");
    }

}
