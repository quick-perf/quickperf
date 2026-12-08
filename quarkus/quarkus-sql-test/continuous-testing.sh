#!/usr/bin/env bash
#
# SPDX-License-Identifier: Apache-2.0
# Copyright 2019-present the original author or authors.
#
# Executes the scenarios of this module under continuous testing (mvn quarkus:test), and checks that the tests failing
# there are the ones failing under mvn verify. Some defects only appear under continuous testing, where Quarkus loads
# the test classes with the class loader of the application, for example a QuickPerf artifact missing from the
# parent-first list of quick-perf-sql-quarkus.
#
# Usage: run mvn verify on this module, then this script with the same Maven arguments, for example:
#   mvn verify -Dquarkus.version=3.27.6.1 -P quarkus-junit5 -Dquarkus.rest.artifact=quarkus-rest
#   bash continuous-testing.sh -Dquarkus.version=3.27.6.1 -P quarkus-junit5 -Dquarkus.rest.artifact=quarkus-rest
# quarkus-version.sh prints these arguments for a Quarkus line or version.
# Under mvn verify, Surefire writes the result of each test of the @QuarkusTest scenarios to
# target/quarkus-scenarios.txt (see QuarkusScenarios). Failsafe writes the results of the @QuarkusIntegrationTest
# scenarios, which continuous testing never executes, to target/quarkus-integration-test-scenarios.txt.
#
# mvn quarkus:test never exits by itself: the script stops it when the tests are completed, or after TIMEOUT seconds
# (default: 900).

set -u
cd "$(dirname "$0")"

EXPECTED_RESULTS=target/quarkus-scenarios.txt
LOG=target/continuous-testing.log
TIMEOUT=${TIMEOUT:-900}

if [ ! -s "$EXPECTED_RESULTS" ]; then
  echo "No $EXPECTED_RESULTS: run mvn verify on this module first, with the same Maven arguments" >&2
  exit 2
fi

# Only the scenarios: the @QuarkusTest classes, nested in the outer tests. The outer tests would execute them with
# nested JUnit launchers. Not the top-level @QuarkusTest classes either, which outer tests execute with JUnit
# configuration parameters that continuous testing cannot apply (see QuarkusScenarios). [$] and not \$: the Quarkus
# configuration replaces \$ with $, an end-of-line anchor, and Quarkus 3.8 then selected every class. Continuous testing
# never executes the @QuarkusIntegrationTest classes, which Failsafe executes under mvn verify. debug=false: no debugger
# port, so that several runs can share a machine. noDeps=true: the QuickPerf artifacts are modules of this repository,
# which Quarkus would otherwise reload with the application instead of loading them parent-first, as it does for a user.
# license.skip=true: Quarkus also executes the license check, which mvn verify has already done, and which only finds
# its header file when Maven runs from the root of the project
${MVN:-mvn} -B -ntp quarkus:test "$@" \
  -Dquarkus.test.type=quarkus-test \
  '-Dquarkus.test.include-pattern=.*[$].*' \
  -Dquarkus.console.color=false \
  -Dquarkus.console.disable-input=true \
  -Dquarkus.analytics.disabled=true \
  -Ddebug=false \
  -DnoDeps=true \
  -Dlicense.skip=true \
  > "$LOG" 2>&1 &
MVN_PID=$!

# quarkus:test runs the tested application in a JVM of its own, which outlives Maven if only Maven is stopped
stop_maven() {
  if [ -r "/proc/$MVN_PID/winpid" ] && command -v powershell.exe > /dev/null; then
    # Git Bash on Windows: neither pkill nor taskkill //T reaches the JVMs, the Windows parent of the Maven JVM being
    # lost. Stop the JVM of the tested application, which names the target directory of this module, and its parent,
    # the JVM of Maven
    MODULE_TARGET_DIRECTORY="$(pwd -W)/target/" powershell.exe -NoProfile -NonInteractive -Command '
      $target = $env:MODULE_TARGET_DIRECTORY.Replace("\", "/").ToLower()
      $jvms = @(Get-CimInstance Win32_Process | Where-Object { $_.Name -eq "java.exe" })
      $jvms | Where-Object { $_.CommandLine -and $_.CommandLine.Replace("\", "/").ToLower().Contains($target) } |
        ForEach-Object {
          $applicationJvm = $_
          $jvms | Where-Object { $_.ProcessId -eq $applicationJvm.ParentProcessId } |
            ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
          Stop-Process -Id $applicationJvm.ProcessId -Force -ErrorAction SilentlyContinue
        }' > /dev/null 2>&1
    kill "$MVN_PID" 2> /dev/null
  elif command -v pkill > /dev/null; then
    pkill -TERM -P "$MVN_PID" 2> /dev/null
    kill "$MVN_PID" 2> /dev/null
  else
    kill "$MVN_PID" 2> /dev/null
  fi
  wait "$MVN_PID" 2> /dev/null
}

# Some Quarkus versions colour the result lines even when asked not to
plain_log() {
  sed -E 's/\x1b\[[0-9;]*m//g' "$LOG"
}

COMPLETED='tests? (are|is) passing|tests? failed \(|No tests found|All [0-9]+ tests? (were|was) skipped'
MVN_ENDED=false
for ((second = 0; second < TIMEOUT; second++)); do
  if plain_log | grep -qE "$COMPLETED"; then
    break
  fi
  if ! kill -0 "$MVN_PID" 2> /dev/null; then
    MVN_ENDED=true
    break
  fi
  sleep 1
done
# Give the failure report, logged after the status line, the time to be written
sleep 5
stop_maven

if ! plain_log | grep -qE "$COMPLETED"; then
  if [ "$MVN_ENDED" = true ]; then
    echo "mvn quarkus:test ended before the tests completed. Log: $LOG" >&2
  else
    echo "Continuous testing did not complete in $TIMEOUT seconds. Log: $LOG" >&2
  fi
  tail -50 "$LOG" >&2
  exit 1
fi

# Continuous testing names a test method <simple class name>#<method>(), the format of target/quarkus-scenarios.txt.
# It names an invocation of a test template <simple class name>#<display name of the invocation> before Quarkus 4, and
# <simple class name>#<method>(<parameter types>) <display name of the invocation> from Quarkus 4 on: the scenarios
# start the display name of an invocation with the display name of its method, and each failed test is reduced to
# <simple class name>#<method>(). Continuous testing also counts one failed invocation per test template: a test
# template of the scenarios has at most one failing invocation (see QuarkusScenarios)
EXPECTED_FAILURES=$(grep -E ' FAILED$' "$EXPECTED_RESULTS" | sed -E 's/ FAILED$//' | sort -u)
ACTUAL_FAILURES=$(plain_log | grep -oE 'Test [A-Za-z0-9_$]+#[A-Za-z0-9_]+\(.* failed' \
                  | sed -E 's/^Test ([A-Za-z0-9_$]+#[A-Za-z0-9_]+)\(.*$/\1()/' | sort -u)
EXPECTED_TESTS=$(grep -c . "$EXPECTED_RESULTS")
ACTUAL_TESTS=$(plain_log | grep -oE '[0-9]+ tests? (were|was) run' | tail -1 | grep -oE '^[0-9]+')

echo "Tests: $ACTUAL_TESTS executed under continuous testing, $EXPECTED_TESTS under mvn verify"
echo "Failed tests under continuous testing:"
echo "${ACTUAL_FAILURES:-(none)}" | sed 's/^/  /'

STATUS=0
if [ "$EXPECTED_FAILURES" != "$ACTUAL_FAILURES" ]; then
  echo "The failed tests are not the ones failing under mvn verify:" >&2
  diff <(echo "$EXPECTED_FAILURES") <(echo "$ACTUAL_FAILURES") >&2
  STATUS=1
fi
if [ "$EXPECTED_TESTS" != "$ACTUAL_TESTS" ]; then
  echo "The number of executed tests differs from mvn verify" >&2
  STATUS=1
fi
# Not a class loading error of the scenarios: Quarkus 3.8 sometimes logs this line when its JUnit extension
# BasicLoggingEnabler reads the configuration in another thread, with another context class loader, and then only
# skips its basic logging
class_loading_errors() {
  grep -E 'NoClassDefFoundError|ClassNotFoundException|ServiceConfigurationError|ClassCastException' "$LOG" \
    | grep -v 'BasicLoggingEnabler failed to retrieve config'
}
if [ -n "$(class_loading_errors)" ]; then
  echo "Class loading errors:" >&2
  class_loading_errors | sort | uniq -c | head -20 >&2
  STATUS=1
fi
# java.class.path names only the launcher jar of Quarkus under continuous testing: QuickPerf then detects Quarkus,
# Hibernate ORM and quick-perf-sql-quarkus with class loaders (see ClassPath in quick-perf-sql-annotations). Checks that
# the failure messages adapted to them are the ones of mvn verify
failure_message_of() {
  plain_log | awk -v record="Test $1 failed" \
    'found && /^[0-9][0-9][0-9][0-9]-[0-9][0-9]-[0-9][0-9] / { exit } found { print } index($0, record) { found = 1 }'
}
check_failure_message() {
  if ! failure_message_of "$1" | grep -qF -- "$2"; then
    echo "The failure message of $1 under continuous testing does not contain: $2" >&2
    STATUS=1
  fi
}
check_failure_message 'MessagesUnderQuarkus#execute_no_sql_statement_expecting_one_select()' \
  'quick-perf-sql-quarkus proxies the JDBC connections of the Quarkus data sources'
check_failure_message 'HibernateOrmWithoutJdbcBatching#persist_three_players_expecting_jdbc_batching()' \
  'quarkus.hibernate-orm.jdbc.statement-batch-size'
if [ $STATUS -ne 0 ]; then
  echo "Log: $LOG" >&2
fi
exit $STATUS
