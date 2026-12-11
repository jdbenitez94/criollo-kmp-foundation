---
title: "Artifact Matrix"
description: "All 16 Maven coordinates under dev.jdbenitez94.criollo, Gradle paths, KMP targets, ABI, and Kover status."
category: "reference"
tags:
  - "reference"
  - "artifacts"
  - "maven"
updated: "2026-12-01"
---

## Artifact Matrix

Group: **`dev.jdbenitez94.criollo`**

Kover column means the published library enforces **100% LINE, BRANCH, and INSTRUCTION** (`koverVerify`). Host/CI caveats: [Testing Inventory](../architecture/testing-inventory.md).

| Artifact ID                     | Gradle Path                    | Targets                           | ABI | Kover |
| :------------------------------ | :----------------------------- | :-------------------------------- | :-: | :---: |
| `bom`                           | `:bom`                         | Java Platform                     |  —  |   —   |
| `coroutines`                    | `:coroutines`                  | KMP (Android, JVM, JS, Wasm, iOS) | ✅  | 100%  |
| `coroutines-compose`            | `:coroutines:compose`          | KMP                               | ✅  | 100%  |
| `coroutines-viewmodel`          | `:coroutines:viewmodel`        | KMP                               | ✅  | 100%  |
| `result`                        | `:result`                      | KMP                               | ✅  | 100%  |
| `runtime`                       | `:runtime`                     | KMP                               | ✅  | 100%  |
| `kryptostore`                   | `:kryptostore`                 | KMP                               | ✅  | 100%  |
| `kryptostore-crypto`            | `:kryptostore:crypto`          | KMP                               | ✅  | 100%  |
| `kryptostore-serializers`       | `:kryptostore:serializers`     | KMP                               | ✅  | 100%  |
| `kryptostore-preferences`       | `:kryptostore:preferences`     | KMP                               | ✅  | 100%  |
| `kryptostore-android-delegates` | `:kryptostore:android`         | KMP                               | ✅  | 100%  |
| `kryptostore-migrate-android`   | `:kryptostore:migrate-android` | KMP                               | ✅  | 100%  |
| `ui`                            | `:ui`                          | KMP                               | ✅  | 100%  |
| `annotations`                   | `:annotations`                 | KMP (Android, JVM, JS, Wasm, iOS) | ✅  | 100%  |
| `testing`                       | `:testing`                     | JVM                               | ✅  | 100%  |
| `project-conventions`           | `:project-conventions`         | Gradle Plugin (JVM)               | ✅  |   —   |
