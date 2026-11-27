---
title: "Testing Utilities"
description: "MainTestDispatcherExtension, TestTags, JUnit 5 meta-annotations, and packaging assertions."
category: "features"
tags:
  - "testing"
  - "junit5"
  - "coroutines"
updated: "2026-11-27"
---

# Testing Utilities

`dev.jdbenitez94.criollo:testing` provides JUnit 5 extensions, tag constants, and packaging assertions.

## Dependency

```kotlin
testImplementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
testImplementation("dev.jdbenitez94.criollo:testing")
```

## Key Helpers

- `MainTestDispatcherExtension` / `@MainTestDispatcher`: installs `Dispatchers.Main` with a `TestDispatcher`.
- `TestTags` (`unit`, `robolectric`, `integration`, `slow`, `docker`) and meta-annotations (`@RobolectricTest`, `@IntegrationTest`, `@SlowTest`, `@DockerTest`).
- `KryptostorePackagingAssertions`: verifies JVM/consumer classpaths exclude forbidden Android/legacy artifacts.
