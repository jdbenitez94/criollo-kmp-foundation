---
title: "Core Architecture"
description: "Monorepo planes, module dependency graph, KMP targets, explicitApi(), ABI validation, and KLIB defense."
category: "architecture"
tags:
  - "architecture"
  - "kmp"
  - "abi"
  - "klib"
updated: "2026-11-27"
---

# Core Architecture

Criollo KMP Foundation is organized into four independent planes under `dev.jdbenitez94.criollo`:

```mermaid
flowchart TD
    BOM["bom<br/>(Version Alignment)"]
    BOM --> COR["coroutines<br/>(+ compose, viewmodel)"]
    BOM --> RES["result<br/>(Outcome + Loadable)"]
    BOM --> RUN["runtime<br/>(retryWithBackoff + runCatchingCancellable)"]
    BOM --> KS["kryptostore<br/>(crypto, serializers, preferences, android, migrate)"]
    BOM --> TOOL["Tooling<br/>(testing, project-conventions)"]
```

## Compiler & Quality Guarantees

- **Targets:** `android`, `jvm`, `js`, `wasmJs`, `iosArm64`, `iosSimulatorArm64` on all KMP library modules.
- **`explicitApi()`:** Enforced on all KMP and JVM library modules.
- **Kotlin 2.x `abiValidation()`:** Tracked `.api` and `.klib.api` dumps verified via `./gradlew apiCheck` and `:project-conventions:checkKotlinAbi`.
- **100% Kover Line Coverage:** Enforced per-module and at root (`./gradlew koverVerify`).
- **KLIB Metadata Defense:** `VerifyKlibMetadata` and `stripAllAndroidxMetadataStubKlibs` prevent AndroidX metadata stub collisions on Compose/Android KMP modules.
