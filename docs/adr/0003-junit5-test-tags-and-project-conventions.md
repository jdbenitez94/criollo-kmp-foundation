---
title: "ADR 0003: JUnit 5 Test Tags and Project Conventions"
description: "Standardize JUnit 5 @Tag filtering, TestingConventionsPlugin, and 180-column ProjectConventionsPlugin."
category: "adr"
tags:
  - "adr"
  - "testing"
  - "conventions"
  - "junit5"
updated: "2026-11-27"
---

# ADR 0003: JUnit 5 Test Tags and Project Conventions

**Status:** Accepted

## Context

Consumer repositories need consistent `.editorconfig` / Detekt v1 & v2 policies and reliable separation
between fast JVM unit tests, sequential Robolectric tests, integration tests, and Docker tests.

## Decision

- Publish `:testing` with `TestTags` (`unit`, `robolectric`, `integration`, `slow`, `docker`)
  and meta-annotations (`@RobolectricTest`, `@IntegrationTest`, `@SlowTest`, `@DockerTest`).
- Publish `dev.jdbenitez94.criollo.testing-conventions` (`TestingConventionsPlugin`) alongside `dev.jdbenitez94.criollo.project-conventions` (`ProjectConventionsPlugin`).
- Standardize `.editorconfig` at `max_line_length = 180` and enforce `MatchingDeclarationName: true` (excluding `*.*.kt` KMP expect/actual files) in Detekt v1/v2.

```mermaid
flowchart LR
    TEST["JUnit 5 Test Task"] -->|"Default"| FAST["Excludes @Tag('robolectric')"]
    TEST -->|"-PincludeTags=..."| CUSTOM["Runs explicit tag filter"]
    ROBO["test*UnitTestRobolectric"] -->|"maxParallelForks = 1"| SEQ["Sequential Robolectric"]
    INTEG["integrationTest"] -->|"includeTags('integration')"| INT["Integration Suite"]
```

## Consequences

- Fast default unit test runs without Robolectric parallel contention, with full CI parity across all Criollo repositories.
