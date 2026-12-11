# Changelog

## [0.2.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.3.1...v0.2.0) (2026-12-11)


### Features

* **build:** add local cloud parity and clear jscpd clones ([#18](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/18)) ([f3ee96e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/f3ee96e2a77990c9c327e11d5682cd8c62f7a940))
* **build:** run Detekt on build-logic ([#20](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/20)) ([d9ce50f](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d9ce50fe63b4763b9351f1dc7fa2f87c19ce4835))
* **ci,docs:** migrate to Gitflow-Linear release flow and refresh project tree ([b90a8a0](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/b90a8a019b74a08c0ec046359c294a0661f7e4da))
* **ci:** hard ruleset sync via Deploy Key bypass ([#26](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/26)) ([d20bb06](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d20bb0608b6ba925737c4b0684236b6ce91aa432))
* **ci:** snapshots from dev and keep tips aligned ([#23](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/23)) ([a402458](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a402458131cccf056f12e73aa9e92b0a8f9ad084))
* coverage toolkit, crypto hardening, and CI polish ([26c70e1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/26c70e12bc353f77de659022e989e30f8cf6dc6a))
* crypto hardening, coverage toolkit, and CI polish ([#78](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/78)) ([dd9edd7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/dd9edd73a32d7cea7b315599912224a83c1f180f))
* initial Criollo KMP Foundation release (0.1.0) ([ea37b83](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/ea37b831896a8a989dd51ecf54843faf944a6464))
* **kryptostore:** remove jsMain eval for strict CSP and wire BroadcastChannel sync ([0bad487](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/0bad487cf5f6a5e319217088bdfeaaa598c79c9c))
* publish kryptostore, result, runtime, and testing ([cae8416](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/cae84161a4913000b55440be5f021fb27b1341cc))


### Bug Fixes

* **ci:** add missing Dokka/detekt POM checksums for OWASP and Docs ([1ab14b8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1ab14b83c9d4541f9209f8d5dc4ba9841acc1f79))
* **ci:** check origin/main ancestry instead of HEAD~1 in release-please gate ([f62fdcf](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/f62fdcf2be0aa1d1c9409601eba88e7395913ab6))
* **ci:** complete verification metadata and pin detekt to Maven Central ([33b8bb1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/33b8bb1b6bd16b57c0b4d948afbc1f84e391e55e))
* **ci:** drop unused mirror var and dedupe build-logic repos ([9d352f6](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9d352f6441a17694fcad9485b9b9d28968d0b70b))
* **ci:** keep Plugin Portal from proxying Central under 429s ([022f137](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/022f137fd62ee63b36370c1fd9bd9bbf71ab4495))
* **ci:** make detekt plugin resolve resilient under Central 429s ([a452a1d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a452a1dda86a04cc757e6d0d00c9ce5098ae8540))
* **ci:** prefer Google Maven mirror and prefetch detekt ([397e9b0](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/397e9b00b93ae8e3d9cee47b6682c91151d0ed3e))
* **ci:** remove workflow_dispatch inputs in sync-dev-to-main for Checkov ([bdef941](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bdef9417c2d78f6e40f5f020fb6c31f534b104aa))
* **ci:** rerun JVM tests without build cache on Kover miss ([ed210ce](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/ed210ceb4bd603d7b64e40edfd1ceb7f43acb449))
* **ci:** resolve build-logic plugins via Portal first ([80cc703](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/80cc703a4cb7815f8233c3309b0ff94587848e65))
* **ci:** skip dev back-sync when origin/dev already contains release ([1af171a](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/1af171a69ed77ff59a44ed15f0bc681e7fd0701e))
* **ci:** use support/&lt;version&gt; for maintenance branches to avoid ref conflict ([bed6161](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bed6161b38296ccf9ff8e18514a912ae4770e259))
* clean CHANGELOG and map Codacy Kover as Kotlin ([bca783b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bca783b0f60a1f2a1021a47123e71822d7b7bc51))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([8146db7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/8146db75064cd495be07838dd8de7d79f7e15309))
* **docs:** remove broken Knowledge Base MOC link from MkDocs home ([92adc6b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/92adc6b968607f3f145df4fa925712084b69278e))
* eliminate Kotlin 2.5.0 compiler warnings and harden sbom CI job ([#82](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/82)) ([243e147](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/243e147f12e815d1d490170437c2f0638e7d8ee4))
* **kryptostore:** replace relative js modules with zero-config web interop ([#61](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/61)) ([bb237fa](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bb237fa3c3c0e31fc804d69df14539f10b244622))
* **kryptostore:** resolve web tryLock deadlock, iOS keychain, DPAPI leak, and error messages ([6157ca5](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6157ca53cf8bc4e8c61e6c2004d1f4648ce41417))
* **kryptostore:** zero-config js interop and sync stabilization ([bb237fa](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bb237fa3c3c0e31fc804d69df14539f10b244622))
* **publish:** auto-publish full Central deployments ([#31](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/31)) ([fa99540](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/fa9954066d3daab7d39062a47b403bf7505c2c88))
* **publish:** gate releases on full Central set ([#34](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/34)) ([5591e3e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/5591e3e5011b7727c03d795ec5d3721e18347745))
* **publish:** include iOS klibs on Maven Central ([#27](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/27)) ([a851bd4](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a851bd478fb5b3bb37800d0ab910aa9e3f282a37))
* **publish:** javadoc jars, finalize CI, README badges ([7f34a33](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/7f34a334f2df2b04d30ade60f47a62d522919bbc))
* **publish:** upload atomic Portal release bundles ([#37](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/37)) ([093af0c](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/093af0c53ae50c7831a3957727cbb8da416adfba))
* **release:** repair release-please workflow YAML ([#35](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/35)) ([5a11d01](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/5a11d017bec806b0b3bbce85cdf9f60998bb9cdb))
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
