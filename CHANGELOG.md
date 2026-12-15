# Changelog

## [0.4.4](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.4.3...v0.4.4) (2026-12-15)

### Bug Fixes

* **ci:** grant packages:write to release callers ([107a744](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/107a744847d4e1565a66e8e778c3fc20ba274457))
* **ci:** open patch release for GitHub Packages publish ([04a3250](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/04a325022b02a784898fb0717c8e1fbbdceddbdd))

## [0.4.3](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.4.2...v0.4.3) (2026-12-13)

### Bug Fixes

* **ci:** harden post-release topology and publish lanes ([fbc86cf](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/fbc86cffd02cf6ba9ce422b0837b6b115e745825))
* **ci:** push support/* via deploy key; drop invalid workflows scope ([47af86e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/47af86ecabcd559a62bca4d8386ca4f1b8c7434b))

## [0.4.2](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.4.1...v0.4.2) (2026-12-12)

### Bug Fixes

* **ci:** fall back when release→dev cherry-pick conflicts ([8765e93](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/8765e9343d02a47b64ba34d56564b31ebfb0effb))

## [0.4.1](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.4.0...v0.4.1) (2026-12-11)

### Bug Fixes

* **ci:** allow missing current tag in Release Please lineage gate ([2d488cd](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/2d488cd7d6401b76abe92b22b66b73e5af81cc04))

## [0.4.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.3.1...v0.4.0) (2026-12-11)

### ⚠ BREAKING CHANGES

* Android SPI requires @InternalCriolloApi; use KryptostoreAndroid.initialize. KryptostorePackagingAssertions moved out of published :testing into :quality:rules.

### Features

* harden 0.4.0 for Saveable (OptIn SPI, full JS/Wasm/iOS CI, publish asserts) ([e27a2b7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/e27a2b7b19504f7f0b9f3f60f10d842363f921dd))

### Bug Fixes

* **build:** enable androidHostTest in KMP convention and fix testing dep ([1c40529](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1c405297abe86b6b31ea19df3381f38f8ef172ed))
* **ci:** add missing Dokka/detekt POM checksums for OWASP and Docs ([1ab14b8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1ab14b83c9d4541f9209f8d5dc4ba9841acc1f79))
* **ci:** complete verification metadata and pin detekt to Maven Central ([33b8bb1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/33b8bb1b6bd16b57c0b4d948afbc1f84e391e55e))
* **ci:** drop unused mirror var and dedupe build-logic repos ([9d352f6](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9d352f6441a17694fcad9485b9b9d28968d0b70b))
* **ci:** keep Plugin Portal from proxying Central under 429s ([022f137](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/022f137fd62ee63b36370c1fd9bd9bbf71ab4495))
* **ci:** make detekt plugin resolve resilient under Central 429s ([a452a1d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a452a1dda86a04cc757e6d0d00c9ce5098ae8540))
* **ci:** prefer Google Maven mirror and prefetch detekt ([397e9b0](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/397e9b00b93ae8e3d9cee47b6682c91151d0ed3e))
* **ci:** rerun JVM tests without build cache on Kover miss ([ed210ce](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/ed210ceb4bd603d7b64e40edfd1ceb7f43acb449))
* **ci:** resolve build-logic plugins via Portal first ([80cc703](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/80cc703a4cb7815f8233c3309b0ff94587848e65))
* **ci:** skip dev back-sync when origin/dev already contains release ([1af171a](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1af171a69ed77ff59a44ed15f0bc681e7fd0701e))
* **ci:** unblock PR checks (DCO, Codacy, verification, detekt) ([a1b47e1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a1b47e194f47fb064b306eae0d8865cc5c43b2fc))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([8146db7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/8146db75064cd495be07838dd8de7d79f7e15309))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([92adc6b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/92adc6b968607f3f145df4fa925712084b69278e))
* harden pre-v0.4.0 remediations for Central, Color CSS, and docs ([3cefd28](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/3cefd28e7b46bbdbbfdbb6625a251789133d8e8e))
* **release:** restore release-please manifest to last tag 0.3.1 ([9687f0d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9687f0dae171e3b0272edc4c864a6b809d50c793))

## [0.4.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.3.1...v0.4.0) (2026-12-11)

### ⚠ BREAKING CHANGES

* **kryptostore:** Android SPI (`AndroidCryptoContextHolder`, `installKryptostoreAndroidFilesDir`) is now `@InternalCriolloApi`; apps must call `KryptostoreAndroid.initialize` (artifact `kryptostore-android-delegates`).
* **testing:** `KryptostorePackagingAssertions` moved out of the published `:testing` artifact into monorepo `:quality:rules`.

### Features

* **kryptostore:** public Android facade `KryptostoreAndroid.initialize` with OptIn-gated SPI
* **ci:** full JS / Wasm browser + iOS simulator test matrix (`allJsBrowserTests`, `allWasmJsBrowserTests`, `allIosSimulatorTests`)
* **publish:** complete Central asserts (jar/aar/klib + sources + javadoc/metadata + `.asc`), human-readable POM names, HTTPS/SSH SCM URLs
* **docs:** SECURITY 0.4.x line, composite-build guide, honest testing inventory

### Bug Fixes

* **docs:** MkDocs home no longer links to excluded `README.md`; composite/quick-start catalogs aligned to 0.4.0

## [0.3.1](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.3.0...v0.3.1) (2026-12-09)

### Bug Fixes

* **ci:** use support/&lt;version&gt; for maintenance branches to avoid ref conflict ([88bfece](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/88bfece26c149e768d76801fc5472cc960d0cb30))

## [0.3.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.2.3...v0.3.0) (2026-12-09)

### Features

* **ci,docs:** migrate to Gitflow-Linear release flow and refresh project tree ([9fc9af4](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9fc9af4d6602289fb36bd7d2086cc363289636fd))
* **kryptostore:** remove jsMain eval for strict CSP and wire BroadcastChannel sync ([0931a19](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/0931a19c8bb1e1888f2b8c657ae9de7fbb09a708))

### Bug Fixes

* **ci:** check origin/main ancestry instead of HEAD~1 in release-please gate ([e9d2f5c](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/e9d2f5cf4d394c8315cb858a86058cfd3b33b766))
* **ci:** remove workflow_dispatch inputs in sync-dev-to-main for Checkov ([43abfa7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/43abfa74b53195f6ea9b8af661f7950aef29e2da))
* **kryptostore:** resolve web tryLock deadlock, iOS keychain, DPAPI leak, and error messages ([79a184d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/79a184dbe06aa0dd7ec5ae14fd1a07fffcc48fd2))

## [0.2.3](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.2.2...v0.2.3) (2026-12-07)

### Bug Fixes

* eliminate Kotlin 2.5.0 compiler warnings and harden sbom CI job ([#82](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/82)) ([042615d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/042615d39f0ab85efd12b04f768189e6d12e6d49))

## [0.2.2](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.2.1...v0.2.2) (2026-12-07)

### Features

* coverage toolkit, crypto hardening, and CI polish ([2f5eed8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/2f5eed85f172a3a3281454d918240bf2659ddf66))
* crypto hardening, coverage toolkit, and CI polish ([#78](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/78)) ([3305585](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/3305585bd5d3050381f243f6c47d64fc3a0fa06f))

## [0.2.1](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.2.0...v0.2.1) (2026-11-12)

### Bug Fixes

* **kryptostore:** replace relative js modules with zero-config web interop ([#61](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/61)) ([a1ebfc8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a1ebfc8c05e22ad9b5dfb840131b6df929223b18))
* **kryptostore:** zero-config js interop and sync stabilization ([a1ebfc8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a1ebfc8c05e22ad9b5dfb840131b6df929223b18))

## [0.2.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.9...v0.2.0) (2026-08-23)

### Features

* publish kryptostore, result, runtime, and testing ([5ee3365](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/5ee3365b07fe739f73d4cb0643ca89b7fb7c9b4f))
* **testing:** add `testing` artifact with JUnit 5 `MainTestDispatcherExtension`
* **build:** adopt JUnit 5 + `@Nested` for JVM tests (`convention.junit5`, aligned with consumer)
* **result:** add Flow `Result` triad (`Loading` / `Success` / `Error`) and `asResult()` (rethrowing `CancellationException`)
* **runtime:** add `retryWithBackoff` with exponential backoff, jitter, `RetryPolicy`, and `runCatchingCancellable` / `suspendRunCatchingCancellable`
* **kryptostore:** add `kryptostore-crypto`, `kryptostore-serializers`,
  `kryptostore`, `kryptostore-preferences`, `kryptostore-android-delegates`,
  and `kryptostore-migrate-android` (Phases A–G)

## [0.1.9](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.8...v0.1.9) (2026-08-22)

### Bug Fixes

* **publish:** upload atomic Portal release bundles ([#37](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/37)) ([a1873eb](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a1873ebe419e6e05f3e0f7aa9c704f32064067f8))

## [0.1.8](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.7...v0.1.8) (2026-08-22)

### Bug Fixes

* **publish:** gate releases on full Central set ([#34](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/34)) ([6cc2c91](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6cc2c9167a1af9ec3caa323a4c24480ec0971bfa))
* **release:** repair release-please workflow YAML ([#35](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/35)) ([5b2ffbd](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/5b2ffbdd5963cd05efb4654f565d87ea77b9534d))

## [0.1.7](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.6...v0.1.7) (2026-08-22)

### Bug Fixes

* **publish:** auto-publish full Central deployments ([#31](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/31)) ([f1dc417](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/f1dc417070013cb8b7b1af1aabf5b8aeebfd0a4a))

## [0.1.6](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.5...v0.1.6) (2026-08-22)

### Bug Fixes

* **publish:** include iOS klibs on Maven Central ([#27](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/27)) ([db66088](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/db660889283c50abc745cbfba826577f35fb4b3c))

## [0.1.5](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.4...v0.1.5) (2026-08-21)

### Features

* **ci:** hard ruleset sync via Deploy Key bypass ([#26](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/26)) ([bfb219b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bfb219b0b8abd3946b998be433939ba0ad2761ab))
* **ci:** snapshots from dev and keep tips aligned ([#23](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/23)) ([57c4b84](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/57c4b84dcbecc4d1166891d6d6ae98f503ec15a4))

## [0.1.4](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.3...v0.1.4) (2026-08-21)

### Features

* **build:** run Detekt on build-logic ([#20](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/20)) ([9ed9374](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9ed9374811fe318069f74eaba5e0e9f70263b989))

## [0.1.3](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.2...v0.1.3) (2026-08-21)

### Features

* **build:** add local cloud parity and clear jscpd clones ([#18](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/18)) ([5f163b3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/5f163b3f81fdaf5efb651eca836897ecf060ea06))

## [0.1.2](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.1...v0.1.2) (2026-08-21)

### Bug Fixes

* clean CHANGELOG and map Codacy Kover as Kotlin ([2d60892](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/2d60892c113ba6dd8414763e1021524593d6c978))

## [0.1.1](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.1.0...v0.1.1) (2026-08-20)

### Bug Fixes

* **publish:** javadoc jars, finalize CI, README badges ([0df7a54](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/0df7a5482ce14ef8cf2bc58885b02e7bc5288112))

## 0.1.0 (2026-08-20)

### Features

* initial Criollo KMP Foundation release (0.1.0) ([e892102](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/e892102e02785b66c544e5d7728f12870ef99f21))

### Bug Fixes

* **security:** bump Kotlin and patch Jackson ([d58b182](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d58b182dbb9e20ea3050cd956be9781684f53d43))
