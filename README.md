<p align="center">
  <img src="assets/logo.svg" alt="Criollo KMP Foundation"/>
</p>

<p align="center">
  <a href="https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/ci.yml"><img src="https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/ci.yml/badge.svg?branch=main&event=push" alt="CI"/></a>
  <a href="https://github.com/jdbenitez94/criollo-kmp-foundation/releases"><img src="https://img.shields.io/github/v/release/jdbenitez94/criollo-kmp-foundation?include_prereleases" alt="Release"/></a>
  <a href="https://kotlinlang.org/docs/releases.html"><img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin"/></a>
  <a href="https://kotlinlang.org/docs/multiplatform.html"><img src="https://img.shields.io/badge/Kotlin_Multiplatform-Platform_Support-%237F52FF?logo=kotlin&logoColor=white" alt="Kotlin Multiplatform"/></a>
  <a href="https://central.sonatype.com/namespace/dev.jdbenitez94.criollo"><img src="https://img.shields.io/maven-central/v/dev.jdbenitez94.criollo/bom.svg" alt="Maven Central"/></a>
  <a href="https://codecov.io/gh/jdbenitez94/criollo-kmp-foundation"><img src="https://codecov.io/gh/jdbenitez94/criollo-kmp-foundation/graph/badge.svg" alt="codecov"/></a>
  <a href="https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/codeql.yml"><img src="https://img.shields.io/github/actions/workflow/status/jdbenitez94/criollo-kmp-foundation/codeql.yml?branch=main&label=CodeQL" alt="CodeQL"/></a>
  <a href="https://criollo-kmp-foundation.jdbenitez94.dev/"><img src="https://img.shields.io/badge/docs-criollo--kmp--foundation.jdbenitez94.dev-00C2FF" alt="Docs"/></a>
  <a href="https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/ci.yml"><img src="https://img.shields.io/badge/Security-OWASP_Scan-brightgreen" alt="OWASP Dependency Check"/></a>
  <a href="https://www.apache.org/licenses/LICENSE-2.0"><img src="https://img.shields.io/badge/License-Apache_2.0-blue.svg" alt="License"/></a>
</p>

Kotlin Multiplatform building blocks for the Criollo architecture under **`dev.jdbenitez94.criollo`** —
covering keyed coroutine execution (`TaskScope`), cancellation-safe `Outcome<T>` & `Loadable<T>`,
resilient `retryWithBackoff`, encrypted multiplatform `KryptoStore`, JUnit 5 test utilities, and shared project conventions.

```mermaid
flowchart TD
    BOM["dev.jdbenitez94.criollo:bom"]
    BOM --> COR["coroutines (+ compose, viewmodel)"]
    BOM --> RES["result (Outcome + Loadable)"]
    BOM --> RUN["runtime (retryWithBackoff + runCatchingCancellable)"]
    BOM --> KS["kryptostore (crypto, serializers, preferences, android, migrate)"]
    BOM --> UI["ui (Color CSS/ARGB + platform primitives)"]
    BOM --> ANN["annotations (@CoverageExclude)"]
    BOM --> TOOL["testing + project-conventions"]
```

## Stability Contract

| Gate                                     | Standard                                                                                   |
|:-----------------------------------------|:-------------------------------------------------------------------------------------------|
| **Line + Branch + Instruction Coverage** | **100%** Kover (`LINE` + `BRANCH` + `INSTRUCTION`) across all 14 published library modules |
| **Binary Compatibility**                 | Kotlin 2.x `abiValidation()` (`.api` + `.klib.api` dumps)                                  |
| **API Surface**                          | `explicitApi()` enforced on all KMP & JVM libraries                                        |
| **Static Analysis**                      | Detekt 2 + KtLint (180-col `.editorconfig`)                                                |
| **KMP Metadata**                         | `VerifyKlibMetadata` + AndroidX stub stripping                                             |
| **Security**                             | OWASP Dependency-Check + GitHub CodeQL                                                     |

## Artifacts

| Artifact                      | Maven name                      | Gradle project                 | Role                                                                                                                                                  |
|:------------------------------|:--------------------------------|:-------------------------------|:------------------------------------------------------------------------------------------------------------------------------------------------------|
| Bill of Materials (BOM)       | `bom`                           | `:bom`                         | Aligns versions of all foundation modules                                                                                                             |
| Core                          | `coroutines`                    | `:coroutines`                  | `TaskScope` registry (`TaskKey`, `TaskPolicy`, …)                                                                                                     |
| ViewModel                     | `coroutines-viewmodel`          | `:coroutines:viewmodel`        | `by taskScope()` on `ViewModel`                                                                                                                       |
| Compose                       | `coroutines-compose`            | `:coroutines:compose`          | `rememberTaskScope()` in Composables                                                                                                                  |
| Outcome & Loadable            | `result`                        | `:result`                      | `Outcome<T>` (`Loading` / `Success` / `Error`), `asOutcome()`, `toOutcome()`, `Loadable<T>`                                                           |
| Runtime                       | `runtime`                       | `:runtime`                     | `retryWithBackoff`, `runCatchingCancellable`                                                                                                          |
| Tooling                       | `project-conventions`           | `:project-conventions`         | Gradle plugins (`project-conventions` + `testing-conventions`)                                                                                        |
| Crypto (KryptoStore)          | `kryptostore-crypto`            | `:kryptostore:crypto`          | Tink / Keystore / Keychain / WebCrypto                                                                                                                |
| Serializers (KryptoStore)     | `kryptostore-serializers`       | `:kryptostore:serializers`     | Encrypted Okio envelope serializers + fail-closed corruption handler                                                                                  |
| Core (KryptoStore)            | `kryptostore`                   | `:kryptostore`                 | Encrypted typed DataStore factories + IndexedDB storage                                                                                               |
| Preferences (KryptoStore)     | `kryptostore-preferences`       | `:kryptostore:preferences`     | Encrypted + plain Preferences DataStore factories                                                                                                     |
| Android DX (KryptoStore)      | `kryptostore-android-delegates` | `:kryptostore:android`         | `Context` property delegates for encrypted/plain stores                                                                                               |
| Migrate Android (KryptoStore) | `kryptostore-migrate-android`   | `:kryptostore:migrate-android` | `LegacyAeadMigration.decryptUnenveloped` + plaintext opt-in via serializers (ESP/third-party are app-owned)                                                |
| UI                            | `ui`                            | `:ui`                          | Compose Multiplatform `Color` CSS/ARGB utilities, `WindowSizeClassProvider`, `PlatformSystemBarStyle`, `SelectableTextScope`, platform input/autofill |
| Annotations                   | `annotations`                   | `:annotations`                 | Multiplatform `@CoverageExclude(why, vararg metrics)` (`CoverageMetric`) and `@InternalCriolloApi`                                                    |
| Testing                       | `testing`                       | `:testing`                     | `MainTestDispatcherExtension`, `TestTags`, meta-annotations                                                                                           |

## Install

```kotlin
dependencies {
    implementation(platform("dev.jdbenitez94.criollo:bom:0.2.1")) // x-release-please-version
    implementation("dev.jdbenitez94.criollo:coroutines")
    implementation("dev.jdbenitez94.criollo:result")
    implementation("dev.jdbenitez94.criollo:runtime")
}
```

## Quick Start

**`TaskScope` (ViewModel / Compose):**

```kotlin
class SignInViewModel : ViewModel() {
    private val tasks by taskScope()

    fun onSubmit() {
        tasks.launch(TaskKey.of("auth.sign_in"), TaskPolicy.SkipIfActive) {
            // side effect
        }
    }
}
```

**`Outcome<T>` & `Loadable<T>`:**

```kotlin
items.asOutcome().collect { outcome ->
    when (outcome) {
        is Outcome.Loading -> Unit
        is Outcome.Success -> render(outcome.data)
        is Outcome.Error -> show(outcome.exception)
    }
}

val outcome: Outcome<Data> = suspendRunCatchingCancellable { api.fetch() }.toOutcome()
```

**`KryptoStore`:**

```kotlin
val stack = createPlatformCryptoStack("my.app")
val runtime = CryptoRuntime(stack).apply { initialize() }
val store = createEncryptedProtoDataStore(
    cipher = runtime.cipher,
    kSerializer = Settings.serializer(),
    defaultValue = Settings(),
    locator = StoreLocator.platform(
        producePath = { KryptostorePaths.file("settings.pb") },
        name = "settings",
    ),
    registry = runtime.registry,
)
```

## Documentation

Site (MkDocs + Dokka API HTML): [criollo-kmp-foundation.jdbenitez94.dev](https://criollo-kmp-foundation.jdbenitez94.dev/)

- [Knowledge Base MOC](docs/README.md)
- [Core Architecture](docs/architecture/core.md)
- [Quick Start](docs/guides/quick-start.md)
- [Artifact Matrix](docs/reference/artifact-matrix.md)
- [Contributing](docs/guides/contributing.md)

## Build & Verification

```bash
./gradlew qualityCheck jvmLibraryTests apiCheck koverVerify verifyKlibMetadata --configuration-cache --configuration-cache-problems=fail
```

## License

[Apache License 2.0](LICENSE)

[ci-badge]: https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/ci.yml/badge.svg?branch=main&event=push
[ci-url]: https://github.com/jdbenitez94/criollo-kmp-foundation/actions/workflows/ci.yml
[release-badge]: https://img.shields.io/github/v/release/jdbenitez94/criollo-kmp-foundation
[release-url]: https://github.com/jdbenitez94/criollo-kmp-foundation/releases
[kotlin-badge]: https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&logoColor=white
[kotlin-url]: https://kotlinlang.org/docs/releases.html
[central-badge]: https://img.shields.io/maven-central/v/dev.jdbenitez94.criollo/coroutines.svg
[central-url]: https://central.sonatype.com/artifact/dev.jdbenitez94.criollo/coroutines
[codecov-badge]: https://codecov.io/gh/jdbenitez94/criollo-kmp-foundation/graph/badge.svg
[codecov-url]: https://codecov.io/gh/jdbenitez94/criollo-kmp-foundation
[docs-badge]: https://img.shields.io/github/deployments/jdbenitez94/criollo-kmp-foundation/github-pages?label=docs
[docs-url]: https://criollo-kmp-foundation.jdbenitez94.dev/
[license-badge]: https://img.shields.io/badge/License-Apache_2.0-blue.svg
[license-url]: https://www.apache.org/licenses/LICENSE-2.0
