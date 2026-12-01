---
title: "Testing Architecture"
description: "JUnit 5 @Tag routing, TestingConventionsPlugin, and 100% Kover line and branch coverage enforcement."
category: "architecture"
tags:
  - "architecture"
  - "testing"
  - "junit5"
  - "kover"
updated: "2026-11-27"
---

# Testing Architecture

- **`commonTest`:** Uses `kotlin.test` across KMP targets (JVM, JS, Wasm, Apple, Android).
- **`jvmTest` / `androidHostTest`:** Uses JUnit Jupiter (`org.junit.jupiter`) with `@Nested` suites and `Strikt` assertions.

```mermaid
flowchart LR
    T["Gradle Test Task"] -->|"Default"| UNIT["Excludes 'robolectric' tag"]
    T -->|"-PincludeTags=..."| TAGS["Runs matching @Tag"]
    R["test*UnitTestRobolectric"] -->|"maxParallelForks = 1"| ROBO["Sequential Robolectric"]
    I["integrationTest"] -->|"includeTags('integration')"| INT["Integration Suite"]
```

## Coverage Gate

All 13 published library modules enforce **100% Kover line and branch coverage** (`CoverageUnit.LINE` + `CoverageUnit.BRANCH`), verified via `./gradlew koverVerify`.
