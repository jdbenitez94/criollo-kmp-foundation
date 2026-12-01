---
title: "KryptoStore Architecture"
description: "6-module encrypted DataStore stack, Envelope v1 wire format, store-derived AAD, and fail-closed corruption policy."
category: "architecture"
tags:
  - "architecture"
  - "kryptostore"
  - "crypto"
updated: "2026-12-01"
---

# KryptoStore Architecture

KryptoStore splits crypto primitives, envelope serialization, DataStore factories, Android delegates, and legacy migration into six focused modules:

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

## Envelope v1 Wire Format & Invariants

- **Wire Format:** `ENCRYPTED_BLOB_MAGIC` + version byte (`1`) + AEAD ciphertext. Frozen compatibility fixtures in `:kryptostore:serializers` guard against accidental format regressions.
- **Store-Derived AAD:** Associated Data is derived per store name (`deriveStoreAssociatedData(storeName)`), preventing ciphertext transplantation between stores.
- **Fail-Closed Corruption Handling:** Unencrypted or tampered payloads throw `CorruptionException` unless `allowPlaintextRead = true` is explicitly enabled for migration.
- **Options snapshot:** Live serializers copy `EncryptedStoreOptions` at construction (`FrozenEncryptedStoreOptions`); later mutation of the builder does not weaken fail-closed / AAD bindings.
- **Migrate module:** Ships `LegacyAeadMigration.decryptUnenveloped` only. ESP / `osipxd` migrations are app-owned (see [Migration](../features/kryptostore-migration.md)).
- **Shared Envelope Helpers:** `EncryptedProtoSerializer` and `EncryptedPreferencesSerializer` share
  `writeEncryptedEnvelope` / `readEncryptedEnvelope` so Proto and Preferences stores enforce identical invariants.
- **Unified Locator (`StoreLocator`):** `StoreLocator.platform(producePath, name)` resolves Okio files on Android/iOS/JVM via `KryptostorePaths` and IndexedDB/localStorage on JS/Wasm.
