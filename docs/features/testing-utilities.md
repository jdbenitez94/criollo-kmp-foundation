---
title: "Testing Utilities"
description: "MainTestDispatcherExtension, TestTags, and JUnit 5 meta-annotations."
category: "features"
tags:
  - "testing"
  - "junit5"
  - "coroutines"
updated: "2026-12-01"
---

## Testing Utilities

`dev.jdbenitez94.criollo:testing` provides JUnit 5 extensions, `@Tag` constants, meta-annotations,
and (via `:annotations`) the `@CoverageExclude` toolkit for Kover.

## Dependency

```kotlin
testImplementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
testImplementation("dev.jdbenitez94.criollo:testing")
```

## Source Set Rules

| Source Set                    | Framework                           | Notes                                               |
| :---------------------------- | :---------------------------------- | :-------------------------------------------------- |
| `commonTest`                  | `kotlin.test`                       | Runs on JVM, JS, Wasm, Apple, Android               |
| `jvmTest` / `androidHostTest` | JUnit Jupiter (`org.junit.jupiter`) | Supports `@Nested`, extensions, parameterized tests |

> [!CAUTION]
> Never mix `kotlin.test.Test` with `useJUnitPlatform()` on JVM — JUnit Jupiter will not discover `kotlin.test.Test` methods. Plain assertion functions from `kotlin.test` remain safe.

## `MainTestDispatcherExtension` & `@MainTestDispatcher`

Installs `Dispatchers.Main` with a `TestDispatcher` for ViewModel and UI tests:

```kotlin
@MainTestDispatcher
class SignInViewModelTest {
    @Test
    fun loads() = runTest {
        // Dispatchers.Main is automatically backed by a TestDispatcher
    }
}
```

## `TestTags` & Meta-Annotations

| Annotation         | Underlying `@Tag`                        | Purpose                                                              |
| :----------------- | :--------------------------------------- | :------------------------------------------------------------------- |
| `@RobolectricTest` | `TestTags.ROBOLECTRIC` (`"robolectric"`) | Excluded by default; runs sequentially in `test*UnitTestRobolectric` |
| `@IntegrationTest` | `TestTags.INTEGRATION` (`"integration"`) | Targeted by `integrationTest`                                        |
| `@SlowTest`        | `TestTags.SLOW` (`"slow"`)               | Long-running tests                                                   |
| `@DockerTest`      | `TestTags.DOCKER` (`"docker"`)           | Containerized tests                                                  |

## `@CoverageExclude`

Surgical Kover exclusions with a required `why` justification (see [`config/kover/README.md`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/config/kover/README.md)):

```kotlin
@CoverageExclude(why = "compose-ir residual after thin syncWith")
fun composeFacade() { /* ... */ }

@CoverageExclude(why = "platform expect stub", CoverageMetric.LINE)
fun platformStub() = Unit

@CoverageExclude(why = "compose restart-group edges", CoverageMetric.BRANCH, CoverageMetric.INSTRUCTION)
fun restartGroupEdge() = Unit
```

See [Annotations](annotations.md) for the full `CoverageMetric` API (`CLASS`, `METHOD`, `LINE`, `BRANCH`, `INSTRUCTION`).

Prefer thinning Compose APIs and behavioral tests before annotating. Never exclude product/business logic (tier C).

Monorepo-only KryptoStore classpath packaging asserts live in `:quality:rules`
(`dev.jdbenitez94.criollo.quality.packaging.KryptostorePackagingAssertions`) and are **not**
published on the `:testing` Maven artifact.
