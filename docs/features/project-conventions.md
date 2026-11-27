---
title: "Project Conventions Plugin"
description: "Gradle plugins to sync .editorconfig (180 cols), Detekt v1/v2 configs, and JUnit 5 @Tag suites."
category: "features"
tags:
  - "conventions"
  - "gradle"
  - "detekt"
  - "ktlint"
updated: "2026-11-27"
---

# Project Conventions Plugin

Publishes two Gradle plugins under `dev.jdbenitez94.criollo:project-conventions`:

- `dev.jdbenitez94.criollo.project-conventions`: syncs `.editorconfig` (180-col line length) and `config/detekt/{detekt.yml, detekt-v2.yml}` (`syncCriolloProjectConventions` / `checkCriolloProjectConventions`).
- `dev.jdbenitez94.criollo.testing-conventions`: configures JUnit 5 `@Tag` filtering (excludes `robolectric` by default, registers sequential `test*UnitTestRobolectric` and `integrationTest`).

```kotlin
plugins {
    id("dev.jdbenitez94.criollo.project-conventions") version "<version>"
    id("dev.jdbenitez94.criollo.testing-conventions") version "<version>"
}
```
