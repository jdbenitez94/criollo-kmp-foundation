#!/usr/bin/env bash
# Warm/resolve included-build plugins with retries for Maven Central / Plugin Portal
# pressure. Cold CI often reports 429s as "Plugin was not found"; Gradle can cache
# that miss, so each retry clears detekt module metadata and re-prefetches.
#
# Usage:
#   bash scripts/ci-resolve-build-logic-plugins.sh [max_attempts] [gradle_args...]
# Defaults: max_attempts=5, gradle_args=(help)
set -euo pipefail

max="${1:-5}"
if [[ "${#}" -gt 0 ]]; then
  shift
fi
if [[ "${#}" -gt 0 ]]; then
  gradle_args=("$@")
else
  gradle_args=(help)
fi

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

bash "${SCRIPT_DIR}/ci-prefetch-build-logic-plugins.sh"

attempt=1
while true; do
  if ./gradlew "${gradle_args[@]}" --no-configuration-cache; then
    exit 0
  fi
  if [[ "${attempt}" -ge "${max}" ]]; then
    echo "::error::Plugin resolve failed after ${max} attempts (${gradle_args[*]})"
    exit 1
  fi
  sleep_s=$((attempt * 35))
  echo "::warning::Plugin resolve failed (attempt ${attempt}/${max}); clearing caches, re-prefetching, retrying in ${sleep_s}s"
  bash "${SCRIPT_DIR}/ci-clear-detekt-cache.sh"
  rm -rf \
    "${HOME}/.m2/repository/dev/detekt" \
    "${HOME}/.m2/repository/org/gradle/kotlin" \
    "${HOME}/.m2/repository/org/jlleitschuh/gradle" \
    "${HOME}/.m2/repository/org/jetbrains/kotlin/kotlin-stdlib/2.4.21" \
    "${HOME}/.m2/repository/org/jetbrains/kotlin/kotlin-gradle-plugins-bom/2.4.21" \
    || true
  bash "${SCRIPT_DIR}/ci-prefetch-build-logic-plugins.sh"
  sleep "${sleep_s}"
  attempt=$((attempt + 1))
done
