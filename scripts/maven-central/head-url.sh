#!/usr/bin/env bash
# Single-URL HEAD check for verify-release-on-central.sh (xargs -P worker).
# Prints "CODE URL" to stdout when the response is not HTTP 200.
set -euo pipefail

url="${1:?url required}"
code="$(
  curl --silent --show-error --connect-timeout 15 --max-time 60 \
    --output /dev/null --write-out '%{http_code}' --head "$url" || echo ERR
)"
if [ "$code" != "200" ]; then
  printf '%s %s\n' "$code" "$url"
fi
