---
title: "Quick Start"
description: "BOM setup, Version Catalog wiring, and end-to-end KMP quickstart for Criollo KMP Foundation."
category: "guides"
tags:
  - "guides"
  - "quickstart"
  - "bom"
  - "kmp"
updated: "2026-12-11"
---

## Quick Start

All Criollo KMP Foundation artifacts live under **`dev.jdbenitez94.criollo`** and are aligned by a single Bill of Materials (`bom`).

> [!TIP]
> Add `implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))` once and omit versions on all individual Criollo module dependencies.
> Keep the catalog version aligned with `ProjectConfig.version` / `version.txt` (see the root README install snippet).

## 1. Version Catalog (`gradle/libs.versions.toml`)

```toml
[versions]
criollo = "0.4.0" # x-release-please-version

[libraries]
criollo-bom = { module = "dev.jdbenitez94.criollo:bom", version.ref = "criollo" }
criollo-annotations = { module = "dev.jdbenitez94.criollo:annotations" }
criollo-coroutines = { module = "dev.jdbenitez94.criollo:coroutines" }
criollo-coroutines-viewmodel = { module = "dev.jdbenitez94.criollo:coroutines-viewmodel" }
criollo-coroutines-compose = { module = "dev.jdbenitez94.criollo:coroutines-compose" }
criollo-result = { module = "dev.jdbenitez94.criollo:result" }
criollo-runtime = { module = "dev.jdbenitez94.criollo:runtime" }
criollo-kryptostore = { module = "dev.jdbenitez94.criollo:kryptostore" }
criollo-kryptostore-crypto = { module = "dev.jdbenitez94.criollo:kryptostore-crypto" }
criollo-kryptostore-serializers = { module = "dev.jdbenitez94.criollo:kryptostore-serializers" }
criollo-kryptostore-preferences = { module = "dev.jdbenitez94.criollo:kryptostore-preferences" }
criollo-kryptostore-android-delegates = { module = "dev.jdbenitez94.criollo:kryptostore-android-delegates" }
criollo-kryptostore-migrate-android = { module = "dev.jdbenitez94.criollo:kryptostore-migrate-android" }
criollo-ui = { module = "dev.jdbenitez94.criollo:ui" }
criollo-testing = { module = "dev.jdbenitez94.criollo:testing" }

[plugins]
criollo-project-conventions = { id = "dev.jdbenitez94.criollo.project-conventions", version.ref = "criollo" }
criollo-testing-conventions = { id = "dev.jdbenitez94.criollo.testing-conventions", version.ref = "criollo" }
```

## 2. Kotlin Multiplatform Setup (`build.gradle.kts`)

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform(libs.criollo.bom))
            implementation(libs.criollo.annotations)
            implementation(libs.criollo.coroutines)
            implementation(libs.criollo.result)
            implementation(libs.criollo.runtime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        jvmTest.dependencies {
            implementation(libs.criollo.testing)
        }
    }
}
```

## 3. End-to-End Usage

### Keyed Coroutines + Outcome + Retry

```kotlin
class ProfileViewModel(
    private val api: ProfileApi,
) : ViewModel() {
    private val tasks by taskScope()
    private val _state = MutableStateFlow<Outcome<Profile>>(Outcome.Loading)
    val state: StateFlow<Outcome<Profile>> = _state.asStateFlow()

    fun refresh() {
        tasks.launch(TaskKey.of("profile.refresh"), TaskPolicy.SkipIfActive) {
            _state.value = Outcome.Loading
            _state.value = suspendRunCatchingCancellable {
                retryWithBackoff(RetryPolicy(maxAttempts = 3)) { api.fetchProfile() }
            }.toOutcome()
        }
    }
}
```

### Encrypted Multiplatform DataStore (`KryptoStore`)

```kotlin
val stack = createPlatformCryptoStack("my.app")
val runtime = CryptoRuntime(stack)

val settingsStore = createEncryptedProtoDataStore(
    cipher = runtime.cipher,
    kSerializer = Settings.serializer(),
    defaultValue = Settings(),
    locator = StoreLocator.platform(
        producePath = { KryptostorePaths.file("settings.pb") },
        name = "settings",
    ),
    registry = runtime.registry,
)
runtime.initialize()
```

> [!NOTE]
> On Android, call `KryptostoreAndroid.initialize(applicationContext)` once in `Application.onCreate()` before accessing `KryptostorePaths` or encrypted stores from `commonMain`.
> That facade is the only public Android entry point; SPI holders require `@OptIn(InternalCriolloApi::class)`.

## Next Steps

- Explore [Managed Tasks (`TaskScope`)](../features/managed-tasks.md)
- Read [Outcome & Loadable](../features/outcome-and-loadable.md)
- Review [Artifact Matrix](../reference/artifact-matrix.md) for all Maven coordinates
- Dogfood unpublished builds via [Composite Build](composite-build.md)
