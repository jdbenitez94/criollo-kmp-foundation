---
title: "Annotations"
description: "Multiplatform @CoverageExclude(why, vararg metrics) and @InternalCriolloApi annotations."
category: "features"
tags:
  - "annotations"
  - "kover"
  - "coverage"
  - "api"
updated: "2026-12-03"
---

## Annotations

The `:annotations` module (`dev.jdbenitez94.criollo:annotations`) ships lightweight Kotlin Multiplatform
annotations with zero JUnit or test-framework dependencies, safe to depend on from `commonMain`.

## Dependency

```kotlin
implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
implementation("dev.jdbenitez94.criollo:annotations")
```

## `@CoverageExclude` & `CoverageMetric`

Marks a class, file, or function as excluded from Kover coverage verification. A non-blank `why`
justification is mandatory.

`CoverageMetric` models all 5 standard coverage counters reported by Kover, JaCoCo, Codecov, and Codacy:
`CLASS`, `METHOD`, `LINE`, `BRANCH`, and `INSTRUCTION`.

```kotlin
import dev.jdbenitez94.criollo.annotations.CoverageExclude
import dev.jdbenitez94.criollo.annotations.CoverageMetric

// Excludes all 5 metrics by default:
@CoverageExclude(why = "platform-expect-stub")
internal fun stub(): Unit = Unit

// Justify specific metrics or combinations:
@CoverageExclude(
    why = "compose-ir-synthetic-edges",
    CoverageMetric.BRANCH,
    CoverageMetric.INSTRUCTION,
)
@Composable
internal fun ThinWrapper() { /* ... */ }
```

> [!NOTE]
> Kover 0.9 `annotatedBy` filters by annotation class name and excludes the declaration across all
> counters; `metrics` documents exact reviewer intent and prepares for metric-scoped filters.

## `@InternalCriolloApi`

Marks internal-facing APIs shared across Criollo modules that require `@OptIn(InternalCriolloApi::class)`
and are not covered by semantic compatibility guarantees.

On Android KryptoStore, prefer the public facade
`KryptostoreAndroid.initialize(context)`. Cross-module holders such as
`AndroidCryptoContextHolder` and `installKryptostoreAndroidFilesDir` are annotated with
`@InternalCriolloApi` and excluded from ABI dumps.

## See also

- [Testing Strategy](../architecture/testing.md)
- [Artifact Matrix](../reference/artifact-matrix.md)
