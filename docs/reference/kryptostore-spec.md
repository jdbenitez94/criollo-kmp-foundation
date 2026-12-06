---
title: "KryptoStore Specification"
description: "Distilled specification and G1-G10 completion checklist for KryptoStore."
category: "reference"
tags:
  - "reference"
  - "kryptostore"
  - "spec"
updated: "2026-12-01"
---

## KryptoStore Specification

KryptoStore implements multiplatform encrypted DataStore persistence across Android, iOS, JVM, JS, and WasmJs.

- **Envelope v1:** Magic header + version byte + `keyId` + AEAD ciphertext with store-derived `AAD`.
- **Fail-closed:** Tampered or unreadable envelopes throw `CorruptionException` unless `allowPlaintextRead = true`.
- **Browser storage:** WebCrypto keys in IndexedDB (`app-crypto`), DataStore payloads in IndexedDB / `localStorage`.
- **Verification:** Covered by `jvmLibraryTests`, `testAndroidHostTest`, `kryptostoreJsBrowserTests`,
  and **100% Kover LINE + BRANCH** (see [Testing Inventory](../architecture/testing-inventory.md)
  for what default PR CI actually runs).
