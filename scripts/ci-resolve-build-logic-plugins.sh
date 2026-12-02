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

gradle_home="${GRADLE_USER_HOME:-${HOME}/.gradle}"

clear_detekt_resolve_cache() {
  # Drop descriptors/files that may pin a 429-shaped "not found" miss across retries.
  shopt -s nullglob
  local paths=(
    "${gradle_home}/caches/modules-2/metadata-"*/descriptors/dev.detekt
    "${gradle_home}/caches/modules-2/metadata-"*/descriptors/io.gitlab.arturbosch.detekt
    "${gradle_home}/caches/modules-2/files-2.1/dev.detekt"
    "${gradle_home}/caches/modules-2/files-2.1/io.gitlab.arturbosch.detekt"
  )
  if [[ "${#paths[@]}" -gt 0 ]]; then
    rm -rf "${paths[@]}"
  fi
  shopt -u nullglob
}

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
  echo "::warning::Plugin resolve failed (attempt ${attempt}/${max}); clearing detekt resolve cache and retrying in ${sleep_s}s"
  clear_detekt_resolve_cache
  sleep "${sleep_s}"
  attempt=$((attempt + 1))
done
