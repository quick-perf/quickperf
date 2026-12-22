/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng;

import org.testng.ITestResult;
import org.testng.TestListenerAdapter;
import org.testng.TestNG;

import java.util.List;

public class TestNGTests {

    private final TestNG testNG;

    private final TestListenerAdapter testListenerAdapter;

    private TestNGTests(TestNG testNG, TestListenerAdapter testListenerAdapter) {
        this.testNG = testNG;
        this.testListenerAdapter = testListenerAdapter;
    }

    public static TestNGTests createInstance(Class<?> testClass) {
        TestNG testNG = new TestNG();
        testNG.setUseDefaultListeners(false);
        testNG.setVerbose(0);
        Class[] testClasses = {testClass};
        testNG.setTestClasses(testClasses);

        TestListenerAdapter testListenerAdapter = new TestListenerAdapter();
        testNG.addListener(testListenerAdapter);

        return new TestNGTests(testNG, testListenerAdapter);
    }

    public TestNGTestsResult run() {
        testNG.run();
        return new TestNGTestsResult(testListenerAdapter);
    }

    public static class TestNGTestsResult {

        private final TestListenerAdapter testListenerAdapter;

        private TestNGTestsResult(TestListenerAdapter testListenerAdapter) {
            this.testListenerAdapter = testListenerAdapter;
        }

        public int getNumberOfFailedTest() {
            List<ITestResult> failedTests = testListenerAdapter.getFailedTests();
            return failedTests.size();
        }

        public int getNumberOfPassedTest() {
            List<ITestResult> passedTests = testListenerAdapter.getPassedTests();
            return passedTests.size();
        }

        public int getNumberOfSkippedTests() {
            return testListenerAdapter.getSkippedTests().size();
        }

        public List<ITestResult> getConfigurationFailures() {
            return testListenerAdapter.getConfigurationFailures();
        }

        public Throwable getThrowableOfFirstTest() {
            List<ITestResult> failedTests = testListenerAdapter.getFailedTests();
            ITestResult firstFailedTestResult = failedTests.get(0);
            return firstFailedTestResult.getThrowable();
        }

    }

}
