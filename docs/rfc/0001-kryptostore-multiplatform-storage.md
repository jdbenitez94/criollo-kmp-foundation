---
title: "RFC 0001: KryptoStore Multiplatform Storage"
description: "Architectural RFC for multiplatform encrypted DataStore across Android, iOS, JVM, JS, and Wasm."
category: "rfc"
tags:
  - "rfc"
  - "kryptostore"
  - "kmp"
updated: "2026-12-01"
---

## RFC 0001: KryptoStore Multiplatform Storage

## Summary

KryptoStore provides a unified, encrypted `androidx.datastore.core.DataStore<T>` abstraction across Android,
iOS, JVM, JS, and WasmJs without exposing platform-specific storage or crypto APIs to `commonMain` callers.

## Module Split

1. `:kryptostore:crypto` — `Cipher`, `CryptoRuntime`, `KeyRotator`, and platform stacks (Android Keystore + Tink, JVM Tink, iOS Keychain, WebCrypto).
2. `:kryptostore:serializers` — `EnvelopeFormat`, `StoreLocator`, `KryptostorePaths`, and fail-closed `OkioSerializer` / `Preferences` adapters.
3. `:kryptostore` — `createEncryptedProtoDataStore` and `createPlainProtoDataStore` factories + `IndexedDbStorage` for Web.
4. `:kryptostore:preferences` — `createEncryptedPreferencesDataStore` and `createPlainPreferencesDataStore`.
5. `:kryptostore:android` — `Context` property delegates (`encryptedProtoDataStore`, `encryptedPreferencesDataStore`).
6. `:kryptostore:migrate-android` — `LegacyAeadMigration.decryptUnenveloped` for raw AEAD blobs;
   plaintext via `allowPlaintextRead`. `EncryptedSharedPreferences` and third-party encrypted DataStore wrappers remain app-owned (forbidden classpath deps).

For the full specification and G1–G10 checklist, see [KryptoStore Spec](../reference/kryptostore-spec.md).
