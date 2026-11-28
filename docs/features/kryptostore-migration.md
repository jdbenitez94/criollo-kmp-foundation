---
title: "KryptoStore Migration"
description: "Migrating plaintext DataStore, EncryptedSharedPreferences, osipxd, and unenveloped AEAD stores."
category: "features"
tags:
  - "kryptostore"
  - "migration"
  - "android"
updated: "2026-11-28"
---

# KryptoStore Migration

`dev.jdbenitez94.criollo:kryptostore-migrate-android` and `EncryptedStoreOptions` provide safe migration paths from legacy Android and plaintext stores into enveloped `KryptoStore`.

```mermaid
flowchart LR
    PLAIN["Plaintext DataStore"] -->|"allowPlaintextRead = true"| KS["KryptoStore Envelope v1"]
    ESP["EncryptedSharedPreferences"] -->|"kryptostore-migrate-android"| KS
    OSIP["osipxd Encrypted DataStore"] -->|"kryptostore-migrate-android"| KS
    AEAD["Unenveloped Tink AEAD"] -->|"kryptostore-migrate-android"| KS
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:kryptostore-migrate-android")
```

## Migration Paths

| Legacy Store | Strategy | Notes |
| :--- | :--- | :--- |
| **Plaintext DataStore** | `EncryptedStoreOptions { allowPlaintextRead = true }` | Reads legacy plaintext once; next write seals it in Envelope v1 |
| **`EncryptedSharedPreferences`** | `:kryptostore:migrate-android` helper | Migrates key-value pairs into `kryptostore-preferences` |
| **Unenveloped Tink AEAD / `osipxd`** | `:kryptostore:migrate-android` helper | Decrypts legacy bytes and re-encrypts with Envelope v1 + store AAD |

## Associated Data (AAD) Fallback

When renaming a store or migrating from a legacy AAD scheme, configure `legacyAssociatedData` in `EncryptedStoreOptions`:

```kotlin
val options = EncryptedStoreOptions {
    associatedData = deriveStoreAssociatedData("settings")
    legacyAssociatedData = oldAadBytes
    allowPlaintextRead = true
}
```

> [!WARNING]
> Keep `allowPlaintextRead = false` (the default) on new stores so tampered or unencrypted payloads fail closed with `CorruptionException`.
