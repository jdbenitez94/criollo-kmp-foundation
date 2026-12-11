#!/usr/bin/env bash
# Prefetch build-logic plugin artifacts so cold CI does not depend on flaky
# Maven Central / Plugin Portal resolve under concurrent job load.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck disable=SC1091
bash "${SCRIPT_DIR}/ci-prefetch-detekt.sh"

portal="${GRADLE_PLUGIN_PORTAL:-https://plugins.gradle.org/m2}"
m2="${HOME}/.m2/repository"

prefetch_maven() {
  local group_path="$1"
  local name="$2"
  local version="$3"
  local ext="$4"
  local base_url="$5"
  local dest_dir="${m2}/${group_path}/${name}/${version}"
  local file="${name}-${version}.${ext}"
  local dest="${dest_dir}/${file}"
  if [[ -f "${dest}" ]]; then
    return 0
  fi
  mkdir -p "${dest_dir}"
  local url="${base_url}/${group_path}/${name}/${version}/${file}"
  echo "Prefetching ${url}"
  if curl -fsSL --retry 5 --retry-delay 2 --retry-all-errors -L -o "${dest}.tmp" "${url}"; then
    mv "${dest}.tmp" "${dest}"
  else
    rm -f "${dest}.tmp"
    echo "::warning::Prefetch missed ${url}"
    return 0
  fi
}

# kotlin-dsl plugin marker (Portal only). Embedded Gradle may still resolve via marker.
prefetch_maven "org/gradle/kotlin/kotlin-dsl" "org.gradle.kotlin.kotlin-dsl.gradle.plugin" "6.7.13" "pom" "${portal}"
prefetch_maven "org/gradle/kotlin" "gradle-kotlin-dsl-plugins" "6.7.13" "pom" "${portal}"
prefetch_maven "org/gradle/kotlin" "gradle-kotlin-dsl-plugins" "6.7.13" "module" "${portal}"
prefetch_maven "org/gradle/kotlin" "gradle-kotlin-dsl-plugins" "6.7.13" "jar" "${portal}"

# ktlint Gradle plugin (Portal marker → Central/Portal artifacts).
prefetch_maven "org/jlleitschuh/gradle/ktlint" "org.jlleitschuh.gradle.ktlint.gradle.plugin" "15.0.1" "pom" "${portal}"
prefetch_maven "org/jlleitschuh/gradle" "ktlint-gradle" "15.0.1" "pom" "${portal}"
prefetch_maven "org/jlleitschuh/gradle" "ktlint-gradle" "15.0.1" "module" "${portal}"
prefetch_maven "org/jlleitschuh/gradle" "ktlint-gradle" "15.0.1" "jar" "${portal}"

# Kotlin artifacts that Portal would otherwise proxy from Central (429 → disables Portal).
mirror="${MAVEN_CENTRAL_MIRROR:-https://maven-central.storage-download.googleapis.com/maven2}"
prefetch_maven "org/jetbrains/kotlin" "kotlin-gradle-plugins-bom" "2.4.21" "pom" "${mirror}"
prefetch_maven "org/jetbrains/kotlin" "kotlin-gradle-plugins-bom" "2.4.21" "module" "${mirror}"
prefetch_maven "org/jetbrains/kotlin" "kotlin-stdlib" "2.4.21" "pom" "${mirror}"
prefetch_maven "org/jetbrains/kotlin" "kotlin-stdlib" "2.4.21" "module" "${mirror}"
prefetch_maven "org/jetbrains/kotlin" "kotlin-stdlib" "2.4.21" "jar" "${mirror}"