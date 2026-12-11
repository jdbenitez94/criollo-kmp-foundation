#!/usr/bin/env bash
# Shared helpers for Maven Central bundle / Central verification scripts.
# Compatible with macOS Bash 3.2 (no namerefs).
#
# Kind matrix (matches Portal layout for Criollo KMP publications):
#   root (non-bom)     → pom jar sources javadoc module
#   root bom           → pom module
#   plugin             → pom
#   platform android   → pom aar sources module
#   platform jvm       → pom jar sources javadoc module
#   platform js|wasmJs → pom klib sources module
#   platform ios*      → pom klib sources module metadata

criollo_path_for_kind() {
  # $1 = base_dir_or_url_prefix, $2 = prefix (artifactId-version), $3 = kind
  local base=$1
  local prefix=$2
  local kind=$3
  case "$kind" in
    pom) printf '%s/%s.pom' "$base" "$prefix" ;;
    jar) printf '%s/%s.jar' "$base" "$prefix" ;;
    aar) printf '%s/%s.aar' "$base" "$prefix" ;;
    klib) printf '%s/%s.klib' "$base" "$prefix" ;;
    sources) printf '%s/%s-sources.jar' "$base" "$prefix" ;;
    javadoc) printf '%s/%s-javadoc.jar' "$base" "$prefix" ;;
    module) printf '%s/%s.module' "$base" "$prefix" ;;
    metadata) printf '%s/%s-metadata.jar' "$base" "$prefix" ;;
    *)
      echo "::error title=Unknown expect kind::${kind}" >&2
      return 1
      ;;
  esac
}

criollo_kinds_for_line() {
  # Prints space-separated kinds for one expected-release-artifacts line kind + args.
  # Args: line_kind art [platform_target]
  local line_kind=$1
  local art=$2
  local platform_target=${3:-}
  case "$line_kind" in
    root)
      if [ "$art" = "bom" ]; then
        printf '%s\n' "pom module"
      else
        printf '%s\n' "pom jar sources javadoc module"
      fi
      ;;
    plugin)
      printf '%s\n' "pom"
      ;;
    platform)
      case "$platform_target" in
        android)
          printf '%s\n' "pom aar sources module"
          ;;
        jvm)
          printf '%s\n' "pom jar sources javadoc module"
          ;;
        js|wasmJs)
          printf '%s\n' "pom klib sources module"
          ;;
        iosArm64|iosSimulatorArm64)
          printf '%s\n' "pom klib sources module metadata"
          ;;
        *)
          echo "::error title=Unknown platform target::${platform_target}" >&2
          return 1
          ;;
      esac
      ;;
    *)
      echo "::error title=Bad expected-artifacts kind::${line_kind}" >&2
      return 1
      ;;
  esac
}

criollo_collect_relative_paths() {
  # Prints one relative filename path per line under art/version/:
  # args: art kind1 kind2...
  # Uses globals RELEASE_VERSION and REQUIRE_SIGNATURES.
  local art=$1
  shift
  local prefix="${art}-${RELEASE_VERSION}"
  local kind path
  for kind in "$@"; do
    path="$(criollo_path_for_kind "${art}/${RELEASE_VERSION}" "$prefix" "$kind")"
    printf '%s\n' "$path"
    if [ "${REQUIRE_SIGNATURES:-true}" = "true" ]; then
      printf '%s.asc\n' "$path"
    fi
  done
}
