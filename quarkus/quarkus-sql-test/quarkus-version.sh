#!/usr/bin/env bash
#
# SPDX-License-Identifier: Apache-2.0
# Copyright 2019-present the original author or authors.
#
# Prints the Maven arguments that run this module against a Quarkus version, in the GITHUB_OUTPUT format:
#   version=<the Quarkus version>
#   maven_args=-Dquarkus.version=<version> -P <quarkus-junit5|quarkus-junit6> -Dquarkus.rest.artifact=<artifact>
#
# Usage: bash quarkus-version.sh <a Quarkus line, such as 3.27 | latest | a version, such as 3.27.6.1>
# A line or "latest" is resolved from Maven Central to its last final release, so that the CI tests a new micro release
# without any change. When Maven Central refuses the request, it is resolved from the local Maven repository.
#
# The arguments that change with the version:
# - the JUnit generation: quarkus-junit5 and quick-perf-junit5 up to Quarkus 3.30, quarkus-junit and quick-perf-junit6
#   from 3.31 on;
# - the Quarkus REST artifact: quarkus-resteasy-reactive up to Quarkus 3.8, quarkus-rest from 3.9 on.

set -euo pipefail

ARGUMENT=${1:?Usage: $0 <Quarkus line, such as 3.27 | latest | Quarkus version>}

releases_on_maven_central() {
  curl -fsS --retry 3 https://repo.maven.apache.org/maven2/io/quarkus/platform/quarkus-bom/maven-metadata.xml \
    | grep -oE '<version>[^<]+</version>' | sed -E 's#</?version>##g'
}

# Maven Central answers 429 (Too Many Requests) to some GitHub runners until the end of the job. In the CI, the local Maven
# repository comes from the cache of the row: the job then tests the Quarkus version of the last cached run, without
# downloading it. A row without a cache gets the one of another row with the same JDK: "latest" can then be an older line.
# The names of the test steps give the version. The warning goes to stderr, because the CI writes stdout to GITHUB_OUTPUT
releases_in_the_local_repository() {
  echo "::warning::Maven Central refused the list of the Quarkus versions: using the ones of the local Maven repository" >&2
  find ~/.m2/repository/io/quarkus/platform/quarkus-bom -name 'quarkus-bom-*.pom' \
    | sed -E 's#^.*/quarkus-bom-(.+)\.pom$#\1#'
}

final_releases() {
  { releases_on_maven_central || releases_in_the_local_repository; } \
    | grep -vE '(Alpha|Beta|CR|RC|M[0-9]|SNAPSHOT)' | sort -V
}

case "$ARGUMENT" in
  latest)
    VERSION=$(final_releases | tail -1) ;;
  *.*.*)
    VERSION=$ARGUMENT ;;
  *.*)
    VERSION=$(final_releases | grep -E "^${ARGUMENT//./\\.}\." | tail -1 || true) ;;
  *)
    echo "Not a Quarkus line or version: $ARGUMENT" >&2
    exit 2 ;;
esac

if [ -z "$VERSION" ]; then
  echo "No final release of Quarkus $ARGUMENT on Maven Central or in the local Maven repository" >&2
  exit 1
fi

MAJOR=$(echo "$VERSION" | cut -d. -f1)
MINOR=$(echo "$VERSION" | cut -d. -f2)

if [ "$MAJOR" -gt 3 ] || { [ "$MAJOR" -eq 3 ] && [ "$MINOR" -ge 31 ]; }; then
  PROFILE=quarkus-junit6
else
  PROFILE=quarkus-junit5
fi

if [ "$MAJOR" -eq 3 ] && [ "$MINOR" -le 8 ]; then
  REST_ARTIFACT=quarkus-resteasy-reactive
else
  REST_ARTIFACT=quarkus-rest
fi

echo "version=$VERSION"
echo "maven_args=-Dquarkus.version=$VERSION -P $PROFILE -Dquarkus.rest.artifact=$REST_ARTIFACT"
