---
title: "JS and Wasm"
description: "Karma Chrome Headless, IndexedDB storage, and WebCrypto notes for JS and WasmJs targets."
category: "guides"
tags:
  - "guides"
  - "js"
  - "wasm"
  - "webcrypto"
updated: "2026-11-27"
---

# JS and Wasm

- **WebCrypto & IndexedDB:** KryptoStore stores keys in IndexedDB (`app-crypto`), never `localStorage`.
- **Browser Tests:** Run `./gradlew kryptostoreJsBrowserTests` (uses Karma Chrome Headless).
- **Yarn Locks:** Verify lockfiles via `./gradlew checkKotlinYarnLocks --no-configuration-cache` or update with `./gradlew upgradeKotlinYarnLocks`.
