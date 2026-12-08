---
title: "Core Architecture"
description: "Monorepo planes, module dependency graph, KMP targets, explicitApi(), ABI validation, Kover 100%, and KLIB defense."
category: "architecture"
tags:
  - "architecture"
  - "kmp"
  - "abi"
  - "klib"
updated: "2026-12-01"
---

## Core Architecture

Criollo KMP Foundation is organized into four independent planes under **`dev.jdbenitez94.criollo`**:

```mermaid
flowchart TD
    BOM["dev.jdbenitez94.criollo:bom"]
    BOM --> COR["coroutines<br/>(+ compose, viewmodel)"]
    BOM --> RES["result<br/>(Outcome + Loadable)"]
    BOM --> RUN["runtime<br/>(retryWithBackoff + runCatchingCancellable)"]
    BOM --> KS["kryptostore<br/>(crypto, serializers, preferences, android, migrate)"]
    BOM --> UI["ui<br/>(Color CSS/ARGB + platform primitives)"]
    BOM --> TOOL["Tooling<br/>(testing, project-conventions)"]
```

## KMP Target Matrix

All **12** KMP library modules (`:coroutines*`, `:result`, `:runtime`, `:kryptostore*`, `:ui`) target:

- `android` (AGP KMP library, `minSdk = 24`, `compileSdk = 37.2`)
- `jvm` (Java 21 toolchain, `-jvm-default=no-compatibility`)
- `js` (Browser / Karma Chrome Headless)
- `wasmJs` (Browser)
- `iosArm64` & `iosSimulatorArm64` (always declared; Ubuntu Quality cross-compiles Apple klibs for `apiCheck`; publish/link on macOS with `-Pcriollo.requireAppleTargets=true`)

## Compiler, ABI & Coverage Guarantees

| Guarantee                  | Enforcement                                                                                                                               |
| :------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------- |
| **Explicit API**           | `explicitApi()` enabled on all KMP & JVM libraries                                                                                        |
| **Binary Compatibility**   | Kotlin 2.x `abiValidation()` (`.api` + `.klib.api`), checked via `./gradlew apiCheck`                                                     |
| **Line + Branch Coverage** | **100%** Kover (`CoverageUnit.LINE` + `CoverageUnit.BRANCH`, `minBound(100)`) per published library and at root (`./gradlew koverVerify`) |
| **KLIB Metadata Defense**  | `VerifyKlibMetadata` + `stripAllAndroidxMetadataStubKlibs` prevent AndroidX stub collisions                                               |
| **Static Analysis**        | Detekt 2.x + KtLint (180-col `.editorconfig`)                                                                                             |
