/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.testng;

import org.quickperf.issue.TestIssue;
import org.quickperf.testlauncher.TestRunnerFromMain;
import org.testng.*;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class TestNGTestRunner implements TestRunnerFromMain.FrameworkTestRunner {

    static class TestMethodInterceptor implements IMethodInterceptor {

        private final String testMethodNameToRun;

        TestMethodInterceptor(String testMethodNameToRun) {
            this.testMethodNameToRun = testMethodNameToRun;
        }

        @Override
        public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
            Predicate<IMethodInstance> selectTestMethod =
                    method -> { ITestNGMethod testNGMethod = method.getMethod();
                                String currentMethodName = testNGMethod.getMethodName();
                                return currentMethodName.equals(testMethodNameToRun);
                              };
            IMethodInstance testMethod = methods.stream()
                                                .filter(selectTestMethod)
                                                .findFirst()
                                                .get();
            return Collections.singletonList(testMethod);
        }

    }

    @Override
    public TestIssue executeTestMethod(Class<?> testClass, String methodName) {
        TestNG testNG = createTestNGInstance(testClass, methodName);

        TestListenerAdapter testListenerAdapter = new TestListenerAdapter();
        testNG.addListener(testListenerAdapter);

        testNG.run();

        List<ITestResult> failedTests = testListenerAdapter.getFailedTests();

        List<Throwable> failuresAsThrowables = convertToThrowables(failedTests);

        return TestIssue.buildInNewJvmFrom(failuresAsThrowables);
    }

    private static TestNG createTestNGInstance(Class<?> testClass, String methodName) {
        TestNG result = new TestNG();
        result.setUseDefaultListeners(false);
        result.setVerbose(0);

        Class[] testClasses = {testClass};
        result.setTestClasses(testClasses);

        IMethodInterceptor methodInterceptor = new TestMethodInterceptor(methodName);
        result.setMethodInterceptor(methodInterceptor);

        return result;
    }

    private List<Throwable> convertToThrowables(List<ITestResult> failedTests) {
        return failedTests.stream()
                          .map(failedTest ->
                                 { Throwable throwable = failedTest.getThrowable();
                                   return throwable.getCause();
                                 }
                               )
                          .collect(Collectors.toList());
    }

}
