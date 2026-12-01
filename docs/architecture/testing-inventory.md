---
title: "Testing Inventory"
description: "Local module × platform verification matrix, plus what default PR CI actually runs."
category: "architecture"
tags:
  - "architecture"
  - "testing"
  - "matrix"
  - "ci"
updated: "2026-12-01"
---

# Testing Inventory

Two different questions: what **can** run locally on a given OS, and what **default PR CI**
(`ci.yml` on `ubuntu-24.04`) executes today.

## Local capability matrix

| Module | `jvmTest` | `androidHostTest` | `jsBrowserTest` | `wasmJs` | `iosSimulatorArm64Test` |
| :--- | :---: | :---: | :---: | :---: | :---: |
| `:coroutines` | ✅ | — | ✅ | ✅ | ✅ |
| `:coroutines:compose` | ✅ | — | ✅ | ✅ | ✅ |
| `:coroutines:viewmodel` | ✅ | — | ✅ | ✅ | ✅ |
| `:result` | ✅ | — | ✅ | ✅ | ✅ |
| `:runtime` | ✅ | — | ✅ | ✅ | ✅ |
| `:kryptostore` | ✅ | — | ✅ | ✅ | ✅ |
| `:kryptostore:crypto` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `:kryptostore:serializers` | ✅ | ✅ | ✅ | ✅ | ✅ |
| `:kryptostore:preferences` | ✅ | — | ✅ | ✅ | ✅ |
| `:kryptostore:android` | ✅ | ✅ | — | — | — |
| `:kryptostore:migrate-android` | ✅ | — | — | — | — |
| `:ui` | ✅ | — | ✅ | ✅ | ✅ |
| `:testing` | ✅ | — | — | — | — |
| `:project-conventions` | ✅ | — | — | — | — |

Notes:

- `:kryptostore:migrate-android` has **`jvmTest` only** (`LegacyAeadMigrationTest`). There is no `androidHostTest` source set.
- macOS Keychain paths in `:kryptostore:crypto` need a macOS host (or the `securityOverride` test seam).
- Real Android Keystore is exercised via instrumentation / device paths; host tests inject a test AEAD factory.

## Default PR CI (Ubuntu)

| Suite | In default PR `ci.yml`? |
| :--- | :---: |
| `qualityCheck` + `jvmLibraryTests` + `apiCheck` + `koverVerify` | ✅ |
| `testAndroidHostTest` (crypto/serializers/android) | ❌ |
| macOS Keychain / Apple simulator tests | ❌ |
| Heavy JS browser / OWASP Dependency-Check | ❌ (gated to `main` / heavy flag) |

Treat a green PR as **Ubuntu JVM + shared KMP compile gates**, not as a full multi-platform proof.
See [Testing Architecture](testing.md) for tags, Robolectric, and the 100% LINE+BRANCH Kover gate.
