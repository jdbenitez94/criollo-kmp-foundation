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

## Testing Inventory

Two different questions: what **can** run locally on a given OS, and what **`ci.yml`**
(ubuntu-24.04 + path-filtered jobs) runs on pushes and PRs to `main` / `dev`.

## Local capability matrix

| Module                         | `jvmTest` | `androidHostTest` | `jsBrowserTest` | `wasmJs` | `iosSimulatorArm64Test` |
| :----------------------------- | :-------- | :---------------- | :-------------- | :------- | :---------------------- |
| `:coroutines`                  | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:coroutines:compose`          | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:coroutines:viewmodel`        | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:result`                      | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:runtime`                     | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:kryptostore`                 | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:kryptostore:crypto`          | Yes       | Yes               | Yes             | Yes      | Yes                     |
| `:kryptostore:serializers`     | Yes       | Yes               | Yes             | Yes      | Yes                     |
| `:kryptostore:preferences`     | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:kryptostore:android`         | Yes       | Yes               | —               | —        | —                       |
| `:kryptostore:migrate-android` | Yes       | —                 | —               | —        | —                       |
| `:ui`                          | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:annotations`                 | Yes       | —                 | Yes             | Yes      | Yes                     |
| `:testing`                     | Yes       | —                 | —               | —        | —                       |
| `:project-conventions`         | Yes       | —                 | —               | —        | —                       |

Notes:

- `:kryptostore:migrate-android` has **`jvmTest` only** (`LegacyAeadMigrationTest`). There is no `androidHostTest` source set.
- macOS Keychain paths in `:kryptostore:crypto` need a macOS host (or the `securityOverride` test seam).
- Real Android Keystore is exercised via instrumentation / device paths; `androidHostTest` swaps
  `androidMasterAeadFactory` to cover Tink + EncryptedSharedPreferences keyset I/O without Keystore.

## PR CI (`ci.yml`) — gate → platform → supply

| Layer    | Suite                                                                                       |                                When it runs                                 |
| :------- | :------------------------------------------------------------------------------------------ | :-------------------------------------------------------------------------: |
| Gate     | `build`: `qualityCheck` + `jvmLibraryTests` + `apiCheck` + `koverVerify` (+ Codecov/Codacy) |                       Always (after path filters job)                       |
| Platform | `kryptostore-android-host-test`                                                             |             Path-filter `kryptostore-android`; **`needs` gate**             |
| Platform | `kryptostore-crypto-android-device-test` (emulator Keystore)                                |             Path-filter `kryptostore-crypto`; **`needs` gate**              |
| Platform | `kryptostore-crypto-macos-jvm-test` (Keychain)                                              |             Path-filter `kryptostore-crypto`; **`needs` gate**              |
| Platform | `kryptostore-crypto-windows-jvm-test` (DPAPI)                                               |             Path-filter `kryptostore-crypto`; **`needs` gate**              |
| Gate     | `kryptostoreJsBrowserTests`                                                                 |               `main` only (`RUN_HEAVY_JOBS`), inside `build`                |
| Supply   | CycloneDX `sbom`                                                                            | Push `main`/`dev`; PRs when `supply` paths or base `main`; **`needs` gate** |
| Supply   | OWASP `security`                                                                            |      Same cadence as SBOM; skipped Dependabot/forks; **`needs` gate**       |
| —        | Apple simulator / full device matrix                                                        |                              Not in default CI                              |

`supply` path filter: `build-logic/**`, `gradle/**`, `**/build.gradle.kts`, `settings.gradle.kts`,
`.github/workflows/**`. Docs-only / `*.md`-only changes are skipped via `paths-ignore` on `ci.yml`
(covered by [`docs.yml`](../../.github/workflows/docs.yml) instead).

Treat a green PR as **Ubuntu JVM + shared KMP compile gates**, plus the path-filtered Kryptostore jobs above—not a full multi-platform proof.
See [Testing Architecture](testing.md) for tags, Robolectric, and the 100% LINE+BRANCH Kover gate.
