---
title: "KryptoStore Architecture"
description: "6-module encrypted DataStore stack, platform crypto backends, envelope format, and fail-closed corruption policy."
category: "architecture"
tags:
  - "architecture"
  - "kryptostore"
  - "crypto"
updated: "2026-11-27"
---

# KryptoStore Architecture

```mermaid
flowchart TD
    APP["Consumer App (commonMain)"] --> KS["kryptostore<br/>(Proto DataStore + IndexedDB)"]
    APP --> PREF["kryptostore-preferences<br/>(Preferences DataStore)"]
    APP --> AND["kryptostore-android-delegates<br/>(Context Delegates)"]
    KS --> SER["kryptostore-serializers<br/>(EnvelopeFormat + StoreLocator)"]
    PREF --> SER
    AND --> KS
    AND --> PREF
    SER --> CRY["kryptostore-crypto<br/>(Tink / Keystore / Keychain / WebCrypto)"]
    MIG["kryptostore-migrate-android"] --> SER
```

## Key Invariants

- **Fail-closed corruption handling:** Unreadable or tampered envelopes throw `CorruptionException` unless `allowPlaintextRead = true` is explicitly configured for migration.
- **Store-derived AAD:** Associated Data is derived per store name so ciphertext cannot be transplanted across stores.
- **Web key isolation:** WebCrypto keys live in IndexedDB (`app-crypto`), never `localStorage`.
