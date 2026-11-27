---
title: "Quick Start"
description: "BOM setup and minimal Gradle dependencies for Criollo KMP Foundation."
category: "guides"
tags:
  - "guides"
  - "quickstart"
  - "bom"
updated: "2026-11-27"
---

# Quick Start

```kotlin
dependencies {
    implementation(platform("dev.jdbenitez94.criollo:bom:<version>"))
    implementation("dev.jdbenitez94.criollo:coroutines")
    implementation("dev.jdbenitez94.criollo:result")
    implementation("dev.jdbenitez94.criollo:runtime")
}
```

With the BOM on the classpath, omit versions on individual module lines. See [Artifact Matrix](../reference/artifact-matrix.md) for all 14 coordinates.
