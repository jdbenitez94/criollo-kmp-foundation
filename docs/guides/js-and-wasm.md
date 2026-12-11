---
title: "JS and Wasm"
description: "Karma Chrome Headless, IndexedDB storage, and WebCrypto notes for JS and WasmJs targets."
category: "guides"
tags:
  - "guides"
  - "js"
  - "wasm"
  - "webcrypto"
updated: "2026-12-11"
---

## JS and Wasm

- **WebCrypto & IndexedDB:** KryptoStore stores keys in IndexedDB (`app-crypto`), never `localStorage`.
- **Browser tests (all published KMP modules):**
  - `./gradlew allJsBrowserTests` — Karma Chrome Headless for every multiplatform library
  - `./gradlew allWasmJsBrowserTests` — WasmJs browser suite (same modules)
  - `./gradlew kryptostoreJsBrowserTests` — KryptoStore subset (includes `:kryptostore:serializers`)
- **Yarn locks (committed):** JS lockfile is `kotlin-js-store/yarn.lock`. The Wasm lockfile path
  `kotlin-js-store/wasm/yarn.lock` is created when Wasm NPM deps appear; the directory may be empty
  until then. Root `yarn.lock` stays gitignored. Verify with
  `./gradlew checkKotlinYarnLocks --no-configuration-cache` or refresh with
  `./gradlew upgradeKotlinYarnLocks`.
- **CI:** Ubuntu `build` always runs `allJsBrowserTests` + `allWasmJsBrowserTests` with Chrome Headless.
