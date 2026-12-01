---
title: "Testing Inventory"
description: "Local module × platform verification matrix, plus what ci.yml runs (always vs path-filtered)."
category: "architecture"
tags:
  - "architecture"
  - "testing"
  - "matrix"
  - "ci"
updated: "2026-12-01"
---

# Testing Inventory

Two different questions: what **can** run locally on a given OS, and what **`ci.yml`**
(ubuntu-24.04 + path-filtered jobs) runs on pushes and PRs to `main` / `dev`.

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
- Real Android Keystore is exercised via instrumentation / device paths; `androidHostTest` swaps
  `androidMasterAeadFactory` to cover Tink + EncryptedSharedPreferences keyset I/O without Keystore.

## PR CI (`ci.yml`)

| Suite | When it runs |
| :--- | :---: |
| `qualityCheck` + `jvmLibraryTests` + `apiCheck` + `koverVerify` (Ubuntu) | Always |
| `testAndroidHostTest` (crypto / serializers / android) | Path-filter: `kryptostore/**`, shared `build-logic/**`, `gradle/libs.versions.toml`, Android SDK action |
| `:kryptostore:crypto:jvmTest` on **macos-15** (`@EnabledOnOs(OS.MAC)` Keychain) | Path-filter: `kryptostore/crypto/**`, shared `build-logic/**`, `gradle/libs.versions.toml` |
| `kryptostoreJsBrowserTests` | `main` only (`RUN_HEAVY_JOBS`) |
| OWASP Dependency-Check | `main` and `dev` (skipped on Dependabot / fork PRs) |
| Apple simulator / full device matrix | Not in default CI |

Treat a green PR as **Ubuntu JVM + shared KMP compile gates**, plus the path-filtered Kryptostore jobs above—not a full multi-platform proof.
See [Testing Architecture](testing.md) for tags, Robolectric, and the 100% LINE+BRANCH Kover gate.
