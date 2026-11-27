---
title: "KryptoStore Migration"
description: "Migrating plaintext DataStore, EncryptedSharedPreferences, osipxd, and unenveloped AEAD stores."
category: "features"
tags:
  - "kryptostore"
  - "migration"
  - "android"
updated: "2026-11-27"
---

# KryptoStore Migration

`dev.jdbenitez94.criollo:kryptostore-migrate-android` provides migration helpers for legacy Android stores.

```mermaid
flowchart LR
    PLAIN["Plaintext DataStore"] -->|"allowPlaintextRead = true"| KS["KryptoStore Envelope v1"]
    ESP["EncryptedSharedPreferences"] -->|"migrate-android"| KS
    AEAD["Unenveloped Tink AEAD"] -->|"migrate-android"| KS
```

See [KryptoStore Spec](../reference/kryptostore-spec.md) for migration invariants and corruption handling.
