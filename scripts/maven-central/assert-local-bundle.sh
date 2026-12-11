#!/usr/bin/env bash
# Fail fast if the local Central bundle is missing any expected release files.
# Run after: ./gradlew publishAllPublicationsToCentralBundleRepository
#
# Required env:
#   RELEASE_VERSION
# Optional env:
#   BUNDLE_DIR (default $PWD/build/central-bundle)
#   GROUP_PATH (default dev/jdbenitez94/criollo)
#   EXPECTED_ARTIFACTS_FILE (default beside this script)
#   REQUIRE_SIGNATURES (default true) — set false for unsigned local dry-runs
set -euo pipefail

: "${RELEASE_VERSION:?}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=assert-common.sh
source "${SCRIPT_DIR}/assert-common.sh"

BUNDLE_DIR="${BUNDLE_DIR:-$PWD/build/central-bundle}"
GROUP_PATH="${GROUP_PATH:-dev/jdbenitez94/criollo}"
EXPECTED_ARTIFACTS_FILE="${EXPECTED_ARTIFACTS_FILE:-${SCRIPT_DIR}/expected-release-artifacts.txt}"
REQUIRE_SIGNATURES="${REQUIRE_SIGNATURES:-true}"

if [ ! -d "$BUNDLE_DIR" ]; then
  echo "::error title=Missing local bundle dir::${BUNDLE_DIR}"
  exit 1
fi
if [ ! -f "$EXPECTED_ARTIFACTS_FILE" ]; then
  echo "::error title=Missing expected artifacts list::${EXPECTED_ARTIFACTS_FILE}"
  exit 1
fi

missing=()
while IFS= read -r line || [ -n "$line" ]; do
  case "$line" in
    ''|\#*) continue ;;
  esac
  # shellcheck disable=SC2086
  set -- $line
  kind="$1"
  case "$kind" in
    root|plugin)
      art="$2"
      platform_target=""
      ;;
    platform)
      art="$2-$3"
      platform_target="$3"
      ;;
    *)
      echo "::error title=Bad expected-artifacts line::${line}"
      exit 1
      ;;
  esac

  kinds_str="$(criollo_kinds_for_line "$kind" "$art" "$platform_target")"
  # shellcheck disable=SC2086
  set -- $kinds_str

  while IFS= read -r rel; do
    [ -z "$rel" ] && continue
    path="${BUNDLE_DIR}/${GROUP_PATH}/${rel}"
    if [ ! -f "$path" ]; then
      missing+=("$path")
    fi
  done < <(criollo_collect_relative_paths "$art" "$@")
done < "$EXPECTED_ARTIFACTS_FILE"

if [ "${#missing[@]}" -ne 0 ]; then
  echo "::error title=Incomplete local Central bundle::Missing ${#missing[@]} expected file(s) under ${BUNDLE_DIR}:"
  printf '  %s\n' "${missing[@]}"
  exit 1
fi

echo "::notice title=Local Central bundle::All expected artifacts/signatures present under ${BUNDLE_DIR} for ${RELEASE_VERSION}"
