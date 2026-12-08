---
title: "KryptoStore Migration"
description: "What ships today for plaintext and unenveloped AEAD migration, and what is intentionally out of scope."
category: "features"
tags:
  - "kryptostore"
  - "migration"
  - "android"
updated: "2026-12-01"
---

## KryptoStore Migration

This page describes the **actual** migration surface in `dev.jdbenitez94.criollo:kryptostore-migrate-android`
and `EncryptedStoreOptions`. Automatic migration from `EncryptedSharedPreferences` or third-party encrypted DataStore wrappers is
**not** shipped (those stacks pull forbidden `security-crypto` / Tink-DataStore dependencies).

```mermaid
flowchart LR
    PLAIN["Plaintext DataStore"] -->|"allowPlaintextRead = true"| KS["KryptoStore Envelope v1"]
    AEAD["Unenveloped Tink AEAD blob"] -->|"LegacyAeadMigration.decryptUnenveloped"| KS
    ESP["EncryptedSharedPreferences"] -.->|"out of scope — app-owned"| APP["App migration code"]
    THIRD["Third-Party Encrypted DataStore"] -.->|"out of scope — app-owned"| APP
    APP -->|"write via Encrypted*Serializer"| KS
```

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:kryptostore-migrate-android")
```

The Android artifact is a thin publish target. The public helper lives in `commonMain`:

- `LegacyAeadMigration.decryptUnenveloped(cipher, ciphertext, associatedData?)`
- Marker object `KryptostoreMigrateAndroid` (no ESP or third-party wrapper APIs)

## Migration Paths

| Legacy Store                                            | Strategy                                              | Notes                                                                                                                                                                                                                            |
| :------------------------------------------------------ | :---------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Plaintext DataStore**                                 | `EncryptedStoreOptions { allowPlaintextRead = true }` | One-shot opt-in. Next write seals Envelope v1. Snapshot options at serializer construction — mutating the builder later does not affect a live serializer.                                                                       |
| **Unenveloped Tink AEAD**                               | `LegacyAeadMigration.decryptUnenveloped`              | Decrypts raw AEAD bytes **without** `SVBLENC1` magic; re-write with `EncryptedProtoSerializer` / `EncryptedPreferencesSerializer`.                                                                                               |
| **`EncryptedSharedPreferences` / third-party wrappers** | App-owned                                             | Documented as out of scope so the library never depends on `androidx.security:security-crypto` or third-party encrypted DataStore wrappers. Decrypt with those libraries in the app, then write through KryptoStore serializers. |

## Associated Data (AAD) Fallback

When renaming a store or migrating from a legacy AAD scheme, configure `legacyAssociatedData`:

```kotlin
val options = EncryptedStoreOptions {
    associatedData = deriveStoreAssociatedData("settings")
    legacyAssociatedData = oldAadBytes
    allowPlaintextRead = true // only for the one migration read path
}
val serializer = EncryptedPreferencesSerializer(
    cipher = cipher,
    options = options,
)
// Later mutation of `options` does not weaken the live serializer.
```

> [!WARNING]
> Keep `allowPlaintextRead = false` (the default) on new stores so tampered or unencrypted payloads fail closed with `CorruptionException`.

## See also

- [KryptoStore Crypto](kryptostore-crypto.md)
- [KryptoStore Architecture](../architecture/kryptostore-architecture.md)
- [KryptoStore Spec](../reference/kryptostore-spec.md)
