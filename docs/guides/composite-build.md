---
title: "Composite Build Consumption"
description: "How to consume unpublished Criollo KMP Foundation artifacts locally via Gradle composite build."
category: "guides"
tags:
  - "guides"
  - "gradle"
  - "composite-build"
updated: "2026-12-06"
---

## Consuming Criollo via Composite Build

To dogfood unpublished Criollo APIs **before** a Maven Central release:

## Option 1 — `mavenLocal()` (default)

```bash
# In criollo-kmp-foundation
./gradlew publishToMavenLocal -Pcriollo.version=0.2.2-SNAPSHOT -Psigning.required=false
```

Published coordinates include `:annotations` (`dev.jdbenitez94.criollo:annotations`) which ships
`dev.jdbenitez94.criollo.annotations.CoverageExclude(why, vararg metrics)` (multiplatform, no JUnit dependency).

## Option 2 — Gradle `includeBuild` (live source edits)

In your consumer project's `settings.gradle.kts` (local only; do not commit machine paths without a property):

```kotlin
val criolloComposite = providers.gradleProperty("criollo.composite.path").orNull
if (!criolloComposite.isNullOrBlank()) {
    includeBuild(criolloComposite) {
        dependencySubstitution {
            substitute(module("dev.jdbenitez94.criollo:annotations")).using(project(":annotations"))
            substitute(module("dev.jdbenitez94.criollo:coroutines")).using(project(":coroutines"))
            substitute(module("dev.jdbenitez94.criollo:result")).using(project(":result"))
            substitute(module("dev.jdbenitez94.criollo:runtime")).using(project(":runtime"))
            substitute(module("dev.jdbenitez94.criollo:ui")).using(project(":ui"))
        }
    }
}
```

Run your consumer build with `-Pcriollo.composite.path=/absolute/path/to/criollo-kmp-foundation`.
