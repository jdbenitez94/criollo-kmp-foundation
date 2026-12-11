#!/usr/bin/env bash
# Poll repo1.maven.org until every expected release file is HTTP 200
# (POM, main artifact, sources, javadoc/metadata as applicable, module, and .asc).
#
# Required env:
#   RELEASE_VERSION
# Optional env:
#   GROUP_PATH (default dev/jdbenitez94/criollo)
#   EXPECTED_ARTIFACTS_FILE (default beside this script)
#   VERIFY_POLL_SECONDS (default 30)
#   VERIFY_TIMEOUT_SECONDS (default 2400 = 40m)
#   REPO_BASE (default https://repo1.maven.org/maven2)
#   REQUIRE_SIGNATURES (default true)
set -euo pipefail

: "${RELEASE_VERSION:?}"

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=assert-common.sh
source "${SCRIPT_DIR}/assert-common.sh"

GROUP_PATH="${GROUP_PATH:-dev/jdbenitez94/criollo}"
EXPECTED_ARTIFACTS_FILE="${EXPECTED_ARTIFACTS_FILE:-${SCRIPT_DIR}/expected-release-artifacts.txt}"
POLL_SECONDS="${VERIFY_POLL_SECONDS:-30}"
TIMEOUT_SECONDS="${VERIFY_TIMEOUT_SECONDS:-2400}"
REPO_BASE="${REPO_BASE:-https://repo1.maven.org/maven2}"
REQUIRE_SIGNATURES="${REQUIRE_SIGNATURES:-true}"

if [ ! -f "$EXPECTED_ARTIFACTS_FILE" ]; then
  echo "::error title=Missing expected artifacts list::${EXPECTED_ARTIFACTS_FILE}"
  exit 1
fi

EXPECTED_URLS=()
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
    EXPECTED_URLS+=("${REPO_BASE}/${GROUP_PATH}/${rel}")
  done < <(criollo_collect_relative_paths "$art" "$@")
done < "$EXPECTED_ARTIFACTS_FILE"

echo "Verifying ${#EXPECTED_URLS[@]} Maven Central files for ${RELEASE_VERSION}…"
deadline=$((SECONDS + TIMEOUT_SECONDS))
URLS_FILE="$(mktemp)"
MISSING_FILE="$(mktemp)"
trap 'rm -f "$URLS_FILE" "$MISSING_FILE"' EXIT
printf '%s\n' "${EXPECTED_URLS[@]}" >"$URLS_FILE"

while true; do
  : >"$MISSING_FILE"
  # Parallel HEAD checks (Central returns quickly; sequential HEADs exceed CI patience).
  xargs -P 16 -I{} bash -c '
    code=$(curl --silent --show-error --connect-timeout 15 --max-time 60 \
      --output /dev/null --write-out "%{http_code}" --head "$1" || echo ERR)
    if [ "$code" != "200" ]; then
      printf "%s %s\n" "$code" "$1"
    fi
  ' _ {} <"$URLS_FILE" >"$MISSING_FILE" || true

  missing_count="$(wc -l <"$MISSING_FILE" | tr -d ' ')"
  if [ "$missing_count" = "0" ]; then
    echo "::notice title=Maven Central::All ${#EXPECTED_URLS[@]} expected files are present for ${RELEASE_VERSION}"
    exit 0
  fi

  if [ "$SECONDS" -ge "$deadline" ]; then
    echo "::error title=Incomplete Maven Central release::Timed out after ${TIMEOUT_SECONDS}s; still missing ${missing_count} / ${#EXPECTED_URLS[@]} files:"
    cat "$MISSING_FILE"
    exit 1
  fi

  echo "Still missing ${missing_count} / ${#EXPECTED_URLS[@]} (retry in ${POLL_SECONDS}s). First gaps:"
  head -n 8 "$MISSING_FILE"
  sleep "$POLL_SECONDS"
done
