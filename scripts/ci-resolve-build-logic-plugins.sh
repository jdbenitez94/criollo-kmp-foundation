#!/usr/bin/env bash
# Warm/resolve included-build plugins with retries for Maven Central / Plugin Portal
# pressure. Cold CI often reports 429s as "Plugin [id: 'dev.detekt'] was not found";
# Gradle can cache that miss, so each retry clears detekt module metadata first.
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

# Seed ~/.m2 from the Google Cloud mirror before the first Gradle resolve.
bash "${SCRIPT_DIR}/ci-prefetch-detekt.sh"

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
  echo "::warning::Plugin resolve failed (attempt ${attempt}/${max}); clearing detekt resolve cache, re-prefetching, retrying in ${sleep_s}s"
  bash "${SCRIPT_DIR}/ci-clear-detekt-cache.sh"
  # Force re-download into m2 on retry (partial/corrupt prefetch).
  rm -rf "${HOME}/.m2/repository/dev/detekt/detekt-gradle-plugin" \
    "${HOME}/.m2/repository/dev/detekt/dev.detekt.gradle.plugin" || true
  bash "${SCRIPT_DIR}/ci-prefetch-detekt.sh"
  sleep "${sleep_s}"
  attempt=$((attempt + 1))
done
