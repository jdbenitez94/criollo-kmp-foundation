#!/usr/bin/env bash
# Runs connectedAndroidDeviceTest with retries for transient Maven Central 429s.
# Invoked via `bash scripts/ci-connected-android-device-test.sh` because
# reactivecircus/android-emulator-runner executes `script` with /usr/bin/sh (dash),
# which rejects bash-only `set -o pipefail`.
set -euo pipefail

attempt=1
max="${CONNECTED_ANDROID_DEVICE_TEST_MAX_ATTEMPTS:-3}"

while true; do
  if ./gradlew :kryptostore:crypto:connectedAndroidDeviceTest --no-configuration-cache; then
    exit 0
  fi
  if [ "${attempt}" -ge "${max}" ]; then
    echo "::error::connectedAndroidDeviceTest failed after ${max} attempts"
    exit 1
  fi
  sleep_s=$((attempt * 20))
  echo "::warning::connectedAndroidDeviceTest failed (attempt ${attempt}/${max}); retrying in ${sleep_s}s"
  sleep "${sleep_s}"
  attempt=$((attempt + 1))
done
