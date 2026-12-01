---
title: "KryptoStore Crypto"
description: "Platform crypto stacks (Tink, Keystore, Keychain, WebCrypto), CryptoRuntime lifecycle, and key rotation."
category: "features"
tags:
  - "kryptostore"
  - "crypto"
  - "tink"
  - "webcrypto"
updated: "2026-12-01"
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
| **JVM** | macOS Keychain master key, else owner-only sealed file under `~/.kryptostore/<appId>/` + encrypted keyset | Google Tink AEAD / StreamingAEAD |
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
- **Cancellation:** `CancellationException` during `initialize()` propagates (not mapped to `Error`).
- **Key Rotation:** `KeyRotator` coordinates multi-key rotation and calls `reEncryptAll()` across
  registered store handles so existing encrypted payloads are re-wrapped under the new primary key.
- **Master-key durability:** macOS create races re-read Keychain after write; Posix/JVM key material
  uses atomic replace; unexpected key lengths fail closed (no silent regenerate).
- **Windows residual (P2):** on Windows the JVM file-backed master-key path does **not** apply Posix
  ACL hardening and does **not** yet use DPAPI / Windows Credential Manager. Treat host-profile
  key files as process-user-readable until a DPAPI-backed store ships; do not assume OS secret
  isolation equivalent to macOS Keychain or Android Keystore. The JVM selector logs an explicit
  `P2 TODO` when `os.name` contains `win` (no partial DPAPI scaffold in-tree).
- **iOS legacy key (C-10):** `readKey()` is fail-closed; uninitialized legacy material is created only
  via `readActiveKeyId()` during `CryptoRuntime.initialize`, matching versioned-key decrypt expectations.
