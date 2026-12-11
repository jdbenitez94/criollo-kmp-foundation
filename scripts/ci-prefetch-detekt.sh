#!/usr/bin/env bash
# Prefetch detekt plugin artifacts into ~/.m2 from the Google Cloud Maven Central
# mirror so cold CI does not depend on repo.maven.apache.org (frequent 429s).
set -euo pipefail

version="${DETEKT_VERSION:-2.0.0-alpha.7}"
mirror="${MAVEN_CENTRAL_MIRROR:-https://maven-central.storage-download.googleapis.com/maven2}"
m2_root="${HOME}/.m2/repository/dev/detekt/detekt-gradle-plugin/${version}"
mkdir -p "${m2_root}"

for ext in pom module jar; do
  file="detekt-gradle-plugin-${version}.${ext}"
  dest="${m2_root}/${file}"
  if [[ -f "${dest}" ]]; then
    continue
  fi
  url="${mirror}/dev/detekt/detekt-gradle-plugin/${version}/${file}"
  echo "Prefetching ${url}"
  curl -fsSL --retry 5 --retry-delay 2 --retry-all-errors -o "${dest}.tmp" "${url}"
  mv "${dest}.tmp" "${dest}"
done

# Marker POM (only needed if resolutionStrategy.useModule is removed later).
marker_root="${HOME}/.m2/repository/dev/detekt/dev.detekt.gradle.plugin/${version}"
marker_file="dev.detekt.gradle.plugin-${version}.pom"
if [[ ! -f "${marker_root}/${marker_file}" ]]; then
  mkdir -p "${marker_root}"
  url="${mirror}/dev/detekt/dev.detekt.gradle.plugin/${version}/${marker_file}"
  if curl -fsSL --retry 3 --retry-delay 2 -o "${marker_root}/${marker_file}.tmp" "${url}"; then
    mv "${marker_root}/${marker_file}.tmp" "${marker_root}/${marker_file}"
  else
    rm -f "${marker_root}/${marker_file}.tmp"
  fi
fi
