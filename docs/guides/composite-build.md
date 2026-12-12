---
title: "Composite Build Consumption"
description: "How to consume unpublished Criollo KMP Foundation artifacts locally via Gradle composite build."
category: "guides"
tags:
  - "guides"
  - "gradle"
  - "composite-build"
updated: "2026-12-11"
---

## Consuming Criollo via Composite Build

To dogfood unpublished Criollo APIs **before** a Maven Central release (for example while
integrating Saveable against a local build of the current catalog version):

## Option 1 — `mavenLocal()` (default)

```bash
# In criollo-kmp-foundation
./gradlew publishToMavenLocal -Pcriollo.version=0.4.1 -Psigning.required=false # x-release-please-version
```

Then depend on `dev.jdbenitez94.criollo:*` at that same version (or the BOM) from the consumer with
`mavenLocal()` ahead of Maven Central in `repositories { }`.

Published coordinates include `:annotations` (`dev.jdbenitez94.criollo:annotations`) which ships
`@InternalCriolloApi` and `@CoverageExclude`. Android apps should call
`KryptostoreAndroid.initialize(context)` once (artifact `kryptostore-android-delegates`) rather
than touching `@InternalCriolloApi` SPI holders directly.

## Option 2 — Gradle `includeBuild` (live source edits)

In your consumer project's `settings.gradle.kts` (local only; do not commit machine paths without a property):

```kotlin
val criolloComposite = providers.gradleProperty("criollo.composite.path").orNull
if (!criolloComposite.isNullOrBlank()) {
    includeBuild(criolloComposite) {
        dependencySubstitution {
            substitute(module("dev.jdbenitez94.criollo:annotations")).using(project(":annotations"))
            substitute(module("dev.jdbenitez94.criollo:coroutines")).using(project(":coroutines"))
            substitute(module("dev.jdbenitez94.criollo:coroutines-compose"))
                .using(project(":coroutines:compose"))
            substitute(module("dev.jdbenitez94.criollo:coroutines-viewmodel"))
                .using(project(":coroutines:viewmodel"))
            substitute(module("dev.jdbenitez94.criollo:result")).using(project(":result"))
            substitute(module("dev.jdbenitez94.criollo:runtime")).using(project(":runtime"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore")).using(project(":kryptostore"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore-crypto"))
                .using(project(":kryptostore:crypto"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore-serializers"))
                .using(project(":kryptostore:serializers"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore-preferences"))
                .using(project(":kryptostore:preferences"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore-android-delegates"))
                .using(project(":kryptostore:android"))
            substitute(module("dev.jdbenitez94.criollo:kryptostore-migrate-android"))
                .using(project(":kryptostore:migrate-android"))
            substitute(module("dev.jdbenitez94.criollo:ui")).using(project(":ui"))
            substitute(module("dev.jdbenitez94.criollo:testing")).using(project(":testing"))
            substitute(module("dev.jdbenitez94.criollo:project-conventions"))
                .using(project(":project-conventions"))
        }
    }
}
```

Run the consumer with `-Pcriollo.composite.path=/absolute/path/to/criollo-kmp-foundation`.

For Saveable, keep the composite path in a local Gradle property (or `~/.gradle/gradle.properties`)
and pin the Version Catalog so BOM/module resolution stays aligned when the composite is disabled:

```toml
criollo = "0.4.1" # x-release-please-version
```
