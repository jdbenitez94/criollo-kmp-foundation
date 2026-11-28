---
title: "KryptoStore Crypto"
description: "Platform crypto stacks (Tink, Keystore, Keychain, WebCrypto), CryptoRuntime lifecycle, and key rotation."
category: "features"
tags:
  - "kryptostore"
  - "crypto"
  - "tink"
  - "webcrypto"
updated: "2026-11-28"
---

# KryptoStore Crypto

`dev.jdbenitez94.criollo.kryptostore.crypto` provides `CryptoRuntime`, `Cipher`, and `KeyRotator` across all KMP targets.

```mermaid
flowchart TD
    RT["CryptoRuntime(stack)"] -->|"Android"| AK["Android Keystore + Tink AEAD"]
    RT -->|"JVM"| JT["JVM Tink AEAD"]
    RT -->|"iOS"| IK["iOS Keychain + Crypto"]
    RT -->|"JS / Wasm"| WC["WebCrypto + IndexedDB (app-crypto)"]
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:kryptostore-crypto")
```

## Platform Stacks

| Target | Key Storage | Cipher Backend |
| :--- | :--- | :--- |
| **Android** | Android Keystore master key + encrypted keyset | Google Tink AEAD / StreamingAEAD |
| **JVM** | Local keyset file | Google Tink AEAD / StreamingAEAD |
| **iOS** | Apple Keychain | Native iOS crypto |
| **JS / Wasm** | IndexedDB (`app-crypto` object store) | Browser WebCrypto API (`AES-GCM`) |

> [!IMPORTANT]
> On JS/Wasm, cryptographic keys stay in IndexedDB (`app-crypto`) and are **never** written to `localStorage`.

## `CryptoRuntime` Lifecycle & Key Rotation

```kotlin
val stack = createPlatformCryptoStack("my.app")
val runtime = CryptoRuntime(stack)
runtime.initialize() // Transitions state to Ready before encrypted DataStore access
```

- **State Machine:** `CryptoRuntime` tracks initialization state (`Uninitialized` → `Ready` or `Error`),
  surfacing initialization failures cleanly instead of silently falling back to plaintext.
- **Key Rotation:** `KeyRotator` coordinates multi-key rotation and calls `reEncryptAll()` across
  registered store handles so existing encrypted payloads are re-wrapped under the new primary key.
