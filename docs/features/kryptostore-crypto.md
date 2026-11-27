---
title: "KryptoStore Crypto"
description: "Platform crypto stacks (Tink, Keystore, Keychain, WebCrypto) and multi-key rotation."
category: "features"
tags:
  - "kryptostore"
  - "crypto"
  - "tink"
  - "webcrypto"
updated: "2026-11-27"
---

# KryptoStore Crypto

`dev.jdbenitez94.criollo.kryptostore.crypto` provides `CryptoRuntime`, `Cipher`, and `KeyRotator` across all KMP targets.

```mermaid
flowchart TD
    RT["CryptoRuntime(stack)"] -->|"Android"| AK["Android Keystore + Tink"]
    RT -->|"JVM"| JT["JVM Tink"]
    RT -->|"iOS"| IK["iOS Keychain"]
    RT -->|"JS / Wasm"| WC["WebCrypto + IndexedDB (app-crypto)"]
```

## Initialization & Rotation

```kotlin
val stack = createPlatformCryptoStack("my.app")
val runtime = CryptoRuntime(stack)
runtime.initialize() // Ready before encrypted use
```

Key rotation re-encrypts registered store handles atomically via `KeyRotator`.
