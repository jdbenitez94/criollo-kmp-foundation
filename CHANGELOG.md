# Changelog

## [0.2.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.3.1...v0.2.0) (2026-12-11)


### Features

* **build:** add local cloud parity and clear jscpd clones ([#18](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/18)) ([f3ee96e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/f3ee96e2a77990c9c327e11d5682cd8c62f7a940))
* **build:** run Detekt on build-logic ([#20](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/20)) ([d9ce50f](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d9ce50fe63b4763b9351f1dc7fa2f87c19ce4835))
* **ci,docs:** migrate to Gitflow-Linear release flow and refresh project tree ([1d05666](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1d05666fbd3e9abbd5d293710a99cfc86d5e6493))
* **ci:** hard ruleset sync via Deploy Key bypass ([#26](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/26)) ([79d46ab](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/79d46ab6e30f671c889dc6a969b78e05953f6726))
* **ci:** snapshots from dev and keep tips aligned ([#23](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/23)) ([b92504d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/b92504d6404fb69b25afbdbd0ce97da50c350b4b))
* coverage toolkit, crypto hardening, and CI polish ([2f5eed8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/2f5eed85f172a3a3281454d918240bf2659ddf66))
* crypto hardening, coverage toolkit, and CI polish ([#78](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/78)) ([3305585](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/3305585bd5d3050381f243f6c47d64fc3a0fa06f))
* initial Criollo KMP Foundation release (0.1.0) ([ea37b83](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/ea37b831896a8a989dd51ecf54843faf944a6464))
* **kryptostore:** remove jsMain eval for strict CSP and wire BroadcastChannel sync ([525bc3e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/525bc3eddc9409a956c867e1e2fcf412f192a1bb))
* publish kryptostore, result, runtime, and testing ([a25b0b1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a25b0b144ce2fc8cde4f8efed785fdba5932e05f))


### Bug Fixes

* **ci:** add missing Dokka/detekt POM checksums for OWASP and Docs ([fda8407](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/fda8407df9976eb30a2228eda47d9361491218ae))
* **ci:** check origin/main ancestry instead of HEAD~1 in release-please gate ([10d39f5](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/10d39f5cadd71ddab86e44b1444c679bbd27634f))
* **ci:** complete verification metadata and pin detekt to Maven Central ([9a0b2d2](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9a0b2d2d72218f2dc09023707b921316e5aa36d8))
* **ci:** drop unused mirror var and dedupe build-logic repos ([6458945](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6458945f39a8ad1174def3f898fb1f5cd13dbbba))
* **ci:** keep Plugin Portal from proxying Central under 429s ([a3d4561](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a3d4561855aa4a56a4cbe98f84afbec47f08018c))
* **ci:** make detekt plugin resolve resilient under Central 429s ([819397e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/819397e134d2a7be54d3d2a274fbcaf35d787da6))
* **ci:** prefer Google Maven mirror and prefetch detekt ([b6029df](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/b6029dfa92eec01388df8b52def649a9b6c1d91d))
* **ci:** remove workflow_dispatch inputs in sync-dev-to-main for Checkov ([511eea6](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/511eea6d7d0b30b4d54c8737f00f0b94e141ce55))
* **ci:** rerun JVM tests without build cache on Kover miss ([85812b0](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/85812b033cf7753d3f6bd01a1ff30735f6114544))
* **ci:** resolve build-logic plugins via Portal first ([9506660](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9506660c20b5b1da8a35471daa64b8d2ce4bf292))
* **ci:** skip dev back-sync when origin/dev already contains release ([17d53f3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/17d53f30cd5ae5d07e5edbfb8bd606ff434c1378))
* **ci:** use support/&lt;version&gt; for maintenance branches to avoid ref conflict ([65e2a82](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/65e2a829d7f37aeab029a9f1c13805207b1c63a0))
* clean CHANGELOG and map Codacy Kover as Kotlin ([bca783b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bca783b0f60a1f2a1021a47123e71822d7b7bc51))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([d14cd59](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d14cd598bd781f3f5bd245cc0b9198d4c97531dd))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([78d305c](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/78d305c4c7b3a53ac827032fb8ee1eb4e3dfd05f))
* eliminate Kotlin 2.5.0 compiler warnings and harden sbom CI job ([#82](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/82)) ([042615d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/042615d39f0ab85efd12b04f768189e6d12e6d49))
* **kryptostore:** replace relative js modules with zero-config web interop ([#61](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/61)) ([6da58e3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6da58e3c23cc1cbf2970959dc6fb9ad8a8955fa8))
* **kryptostore:** resolve web tryLock deadlock, iOS keychain, DPAPI leak, and error messages ([bc66ecb](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bc66ecb6153ae2af2a7bab739eab5b57d1ca09fb))
* **kryptostore:** zero-config js interop and sync stabilization ([6da58e3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6da58e3c23cc1cbf2970959dc6fb9ad8a8955fa8))
* **publish:** auto-publish full Central deployments ([#31](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/31)) ([7a0a6b9](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/7a0a6b93f29d4be6b000b2b899d34040696300a2))
* **publish:** gate releases on full Central set ([#34](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/34)) ([bac84f3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bac84f376d8d1db9e22ad554c286129eda17ea24))
* **publish:** include iOS klibs on Maven Central ([#27](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/27)) ([17354b4](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/17354b4716cab22b6e7361c808d419c7d5389e9e))
* **publish:** javadoc jars, finalize CI, README badges ([7f34a33](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/7f34a334f2df2b04d30ade60f47a62d522919bbc))
* **publish:** upload atomic Portal release bundles ([#37](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/37)) ([c596cb8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/c596cb8e5f4edd817c1af377e6ceaed9cf457a26))
* **release:** repair release-please workflow YAML ([#35](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/35)) ([9c8cdd2](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9c8cdd22f21ad676ca322d18edc0baa4f5f68ff0))
* **security:** bump Kotlin and patch Jackson ([56637b7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/56637b74574575caec86e8660b90c20a0ec571b2))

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
