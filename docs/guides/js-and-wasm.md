---
title: "JS and Wasm"
description: "Karma Chrome Headless, IndexedDB storage, and WebCrypto notes for JS and WasmJs targets."
category: "guides"
tags:
  - "guides"
  - "js"
  - "wasm"
  - "webcrypto"
updated: "2026-12-01"
---

## JS and Wasm

- **WebCrypto & IndexedDB:** KryptoStore stores keys in IndexedDB (`app-crypto`), never `localStorage`.
- **Browser Tests:** Run `./gradlew kryptostoreJsBrowserTests` (uses Karma Chrome Headless).
- **Yarn locks (committed):** Kotlin stores lockfiles at `kotlin-js-store/yarn.lock` (JS) and
  `kotlin-js-store/wasm/yarn.lock` (Wasm when NPM deps exist). They are versioned in git; root
  `yarn.lock` stays gitignored. Verify with `./gradlew checkKotlinYarnLocks --no-configuration-cache`
  or refresh with `./gradlew upgradeKotlinYarnLocks`.
