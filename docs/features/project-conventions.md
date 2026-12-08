---
title: "Project Conventions Plugin"
description: "Gradle plugins to sync .editorconfig (180 cols), Detekt v1/v2 configs, and JUnit 5 @Tag suites."
category: "features"
tags:
  - "conventions"
  - "gradle"
  - "detekt"
  - "ktlint"
updated: "2026-12-01"
---

## Project Conventions Plugin

`dev.jdbenitez94.criollo:project-conventions` publishes two Gradle plugins for consumer repositories.

## 1. `dev.jdbenitez94.criollo.project-conventions`

Syncs the canonical style and static-analysis files packaged from this monorepo:

| Synced File                   | Role                                                                             |
| :---------------------------- | :------------------------------------------------------------------------------- |
| `.editorconfig`               | KtLint / IDE indent, imports, trailing commas, `max_line_length = 180`           |
| `config/detekt/detekt.yml`    | Detekt 1.x policy (`formatting: active: false`, `MatchingDeclarationName: true`) |
| `config/detekt/detekt-v2.yml` | Detekt 2.x policy (`ComplexCondition: 4`, `LargeClass: 1200`, `ReturnCount: 5`)  |

```kotlin
plugins {
    id("dev.jdbenitez94.criollo.project-conventions") version "<version>"
}

criolloProjectConventions {
    includeEditorConfig.set(true)
    includeDetektV1.set(true)
    includeDetektV2.set(true)
    attachCheckToLifecycle.set(true) // Fails `check` on drift after first sync
}
```

Commands: `./gradlew syncCriolloProjectConventions` and `./gradlew checkCriolloProjectConventions`.

## 2. `dev.jdbenitez94.criollo.testing-conventions`

Configures JUnit 5 `@Tag` filtering across `Test` tasks:

- Excludes `robolectric` by default on standard `test` / `test*UnitTest` tasks.
- Overrides exclusions when `-PincludeTags=...` or `-PexcludeTags=...` is passed.
- Registers sequential `test*UnitTestRobolectric` (`maxParallelForks = 1`) and `integrationTest`.

```kotlin
plugins {
    id("dev.jdbenitez94.criollo.testing-conventions") version "<version>"
}

criolloTesting {
    excludeTagsByDefault.set(setOf("robolectric"))
    registerRobolectricTask.set(true)
    registerIntegrationTask.set(true)
}
```
