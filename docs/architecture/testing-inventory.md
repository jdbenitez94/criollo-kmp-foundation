---
title: "Testing Inventory"
description: "Declared targets vs compiled artifacts vs what CI actually runs for each Criollo module."
category: "architecture"
tags:
  - "testing"
  - "ci"
  - "kmp"
updated: "2026-12-11"
---

## Testing Inventory

Legend for platform columns:

| Value    | Meaning                               |
| :------- | :------------------------------------ |
| Declared | Target exists in the KMP convention   |
| Compiled | Artifact is produced (ABI / publish)  |
| Tested   | Automated tests run in default CI     |
| N/A      | Target not declared for this module   |

### Published library modules

| Module                         | JVM                 | Android host                 | JS browser                   | WasmJs browser               | iOS simulator                |
| :----------------------------- | :------------------ | :--------------------------- | :--------------------------- | :--------------------------- | :--------------------------- |
| `:annotations`                 | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:coroutines`                  | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:coroutines:compose`          | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:coroutines:viewmodel`        | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:result`                      | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:runtime`                     | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:kryptostore`                 | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:kryptostore:crypto`          | Tested              | Tested (gate + path job)     | Tested                       | Tested                       | Tested                       |
| `:kryptostore:serializers`     | Tested              | Tested (gate + path job)     | Tested                       | Tested                       | Tested                       |
| `:kryptostore:preferences`     | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:kryptostore:android`         | Tested              | Tested (gate + path job)     | Declared empty / not tested  | Declared empty / not tested  | Declared empty / not tested  |
| `:kryptostore:migrate-android` | Tested              | Declared host (no sources)   | Declared empty / not tested  | Declared empty / not tested  | Declared empty / not tested  |
| `:ui`                          | Tested              | N/A                          | Tested                       | Tested                       | Tested                       |
| `:testing`                     | Tested (JVM-only)   | N/A                          | N/A                          | N/A                          | N/A                          |
| `:project-conventions`         | Tested (JVM-only)   | N/A                          | N/A                          | N/A                          | N/A                          |

Notes:

- `:kryptostore:migrate-android` has **`jvmTest` only** (`LegacyAeadMigrationTest`). There is no `androidHostTest` source set.
- macOS Keychain / Windows DPAPI paths in `:kryptostore:crypto` use path-filtered OS jobs in addition to the Ubuntu gate.
- Real Android Keystore is exercised via instrumentation / device paths; `androidHostTest` swaps
  `androidMasterAeadFactory` to cover Tink + EncryptedSharedPreferences keyset I/O without Keystore.
- Android-only modules still **declare** Apple/JS/Wasm targets for empty metadata publications; they are **not** part of `allJsBrowserTests` / `allWasmJsBrowserTests` / `allIosSimulatorTests`.

## PR CI (`ci.yml`) — gate → platform → supply

| Layer    | Suite                                                                                          | When it runs                                                                                      |
| :------- | :--------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------ |
| Gate     | `build`: `qualityCheck` + `jvmLibraryTests` + `apiCheck` + `koverVerify` (+ Codecov/Codacy)    | Always (after path filters job)                                                                   |
| Gate     | `allJsBrowserTests` + `allWasmJsBrowserTests`                                                  | Always in `build` (Chrome Headless)                                                               |
| Gate     | `ios-simulator-tests` → `allIosSimulatorTests`                                                 | Always after gate (`macos-15`)                                                                    |
| Platform | `kryptostore-android-host-test`                                                                | Path-filter `kryptostore-android`; **`needs` gate** (also covered inside `jvmLibraryTests`)       |
| Platform | `kryptostore-crypto-android-device-test` (emulator Keystore)                                   | Path-filter `kryptostore-crypto`; **`needs` gate**                                                |
| Platform | `kryptostore-crypto-macos-jvm-test` (Keychain)                                                 | Path-filter `kryptostore-crypto`; **`needs` gate**                                                |
| Platform | `kryptostore-crypto-windows-jvm-test` (DPAPI)                                                  | Path-filter `kryptostore-crypto`; **`needs` gate**                                                |
| Supply   | CycloneDX `sbom`                                                                               | Push `main`/`dev`; PRs when `supply` paths or base `main`; **`needs` gate**                       |
| Supply   | OWASP `security`                                                                               | Same cadence as SBOM; skipped Dependabot/forks; **`needs` gate**                                  |

Root aggregators: `allJsBrowserTests`, `allWasmJsBrowserTests`, `allIosSimulatorTests`, plus legacy
`kryptostoreJsBrowserTests` (subset including serializers).

`supply` path filter: `build-logic/**`, `gradle/**`, `**/build.gradle.kts`, `settings.gradle.kts`,
`.github/workflows/**`. Docs-only / `*.md`-only changes are skipped via `paths-ignore` on `ci.yml`
(covered by [`docs.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/docs.yml) instead).

Treat a green PR as **Ubuntu JVM + JS/Wasm browser tests + macOS iOS simulator tests**, plus the
path-filtered Kryptostore OS/device jobs above.
See [Testing Architecture](testing.md) for tags, Robolectric, and the 100% LINE+BRANCH+INSTRUCTION Kover gate.
