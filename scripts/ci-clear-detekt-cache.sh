#!/usr/bin/env bash
# Drop Gradle module metadata/files for detekt so a Maven Central 429 miss
# does not stick across CI retries.
set -euo pipefail

gradle_home="${GRADLE_USER_HOME:-${HOME}/.gradle}"
shopt -s nullglob
paths=(
  "${gradle_home}/caches/modules-2/metadata-"*/descriptors/dev.detekt
  "${gradle_home}/caches/modules-2/metadata-"*/descriptors/io.gitlab.arturbosch.detekt
  "${gradle_home}/caches/modules-2/files-2.1/dev.detekt"
  "${gradle_home}/caches/modules-2/files-2.1/io.gitlab.arturbosch.detekt"
)
if [[ "${#paths[@]}" -gt 0 ]]; then
  rm -rf "${paths[@]}"
fi
shopt -u nullglob
