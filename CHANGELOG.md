# Changelog

## Unreleased

### Features

* **kryptostore:** add `StoreLocator` (`Platform`, `File`, `Named`), `KryptostorePaths`, and Web multi-key keyring rotation (#48)
* **kryptostore:** unify `KryptostoreAndroid.initialize(context)` to register both `AndroidCryptoContextHolder` and `KryptostorePaths`
* **kryptostore:** apply `StoreLocator.Platform` default store name consistently across file and web targets

### Bug Fixes

* **kryptostore:** scope `WebIndexedDbLockRegistry` reentrancy to the current coroutine context instead of a shared counter
* **kryptostore:** keep `ByteArray` pinned across `SecRandomCopyBytes` and reject unknown non-legacy key IDs on iOS
* **kryptostore:** deduplicate concurrent `ensureKeyring` calls per `appId` in the WebCrypto worker

## [0.2.0](https://github.com/jdbenitez94/criollo-kmp-foundation/compare/v0.2.1...v0.2.0) (2026-12-06)


### Features

* **build:** add local cloud parity and clear jscpd clones ([#18](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/18)) ([f3ee96e](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/f3ee96e2a77990c9c327e11d5682cd8c62f7a940))
* **build:** run Detekt on build-logic ([#20](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/20)) ([d9ce50f](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/d9ce50fe63b4763b9351f1dc7fa2f87c19ce4835))
* **ci:** hard ruleset sync via Deploy Key bypass ([#26](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/26)) ([79d46ab](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/79d46ab6e30f671c889dc6a969b78e05953f6726))
* **ci:** snapshots from dev and keep tips aligned ([#23](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/23)) ([b92504d](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/b92504d6404fb69b25afbdbd0ce97da50c350b4b))
* coverage toolkit, crypto hardening, and CI polish ([2f5eed8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/2f5eed85f172a3a3281454d918240bf2659ddf66))
* initial Criollo KMP Foundation release (0.1.0) ([ea37b83](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/ea37b831896a8a989dd51ecf54843faf944a6464))
* publish kryptostore, result, runtime, and testing ([a25b0b1](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/a25b0b144ce2fc8cde4f8efed785fdba5932e05f))


### Bug Fixes

* clean CHANGELOG and map Codacy Kover as Kotlin ([bca783b](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bca783b0f60a1f2a1021a47123e71822d7b7bc51))
* **kryptostore:** replace relative js modules with zero-config web interop ([#61](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/61)) ([6da58e3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6da58e3c23cc1cbf2970959dc6fb9ad8a8955fa8))
* **kryptostore:** zero-config js interop and sync stabilization ([6da58e3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/6da58e3c23cc1cbf2970959dc6fb9ad8a8955fa8))
* **publish:** auto-publish full Central deployments ([#31](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/31)) ([7a0a6b9](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/7a0a6b93f29d4be6b000b2b899d34040696300a2))
* **publish:** gate releases on full Central set ([#34](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/34)) ([bac84f3](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/bac84f376d8d1db9e22ad554c286129eda17ea24))
* **publish:** include iOS klibs on Maven Central ([#27](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/27)) ([17354b4](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/17354b4716cab22b6e7361c808d419c7d5389e9e))
* **publish:** javadoc jars, finalize CI, README badges ([7f34a33](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/7f34a334f2df2b04d30ade60f47a62d522919bbc))
* **publish:** upload atomic Portal release bundles ([#37](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/37)) ([c596cb8](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/c596cb8e5f4edd817c1af377e6ceaed9cf457a26))
* **release:** repair release-please workflow YAML ([#35](https://github.com/jdbenitez94/criollo-kmp-foundation/issues/35)) ([9c8cdd2](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/9c8cdd22f21ad676ca322d18edc0baa4f5f68ff0))
* **security:** bump Kotlin and patch Jackson ([56637b7](https://github.com/jdbenitez94/criollo-kmp-foundation/commit/56637b74574575caec86e8660b90c20a0ec571b2))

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
