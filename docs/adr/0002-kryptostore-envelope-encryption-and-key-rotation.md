---
title: "ADR 0002: KryptoStore Envelope Encryption and Key Rotation"
description: "Versioned binary envelope format, fail-closed corruption handling, and multiplatform key rotation."
category: "adr"
tags:
  - "adr"
  - "kryptostore"
  - "security"
  - "encryption"
updated: "2026-12-01"
---

## ADR 0002: KryptoStore Envelope Encryption and Key Rotation

**Status:** Accepted

## Context

Multiplatform DataStore persistence requires consistent authenticated encryption across Android, iOS, JVM, JS, and Wasm without leaking plaintext on corruptions or breaking key rotation.

## Decision

- Wrap every encrypted payload in a versioned binary envelope (`magic + version + keyId + ciphertext`) with derived store-specific Associated Data (`AAD`).
- Enforce **fail-closed** `CorruptionHandler` semantics by default (`allowPlaintextRead = false`).
- Support multi-key rotation via `CryptoRuntime` and `KeyRotator` (`reEncryptAll` across registered store handles).

```mermaid
flowchart TD
    PLAIN["Plaintext Bytes / Proto"] -->|"Cipher.encrypt(aad)"| ENV["Binary Envelope v1<br/>(Magic + Version + KeyId + AEAD)"]
    ENV -->|"Android / JVM / iOS"| FILE["Okio FileSystem"]
    ENV -->|"JS / Wasm"| IDB["IndexedDB (app-crypto)"]
```

## Consequences

- Uniform wire format across all KMP targets; frozen compatibility fixtures in `:kryptostore:serializers` guard against accidental format regressions.
