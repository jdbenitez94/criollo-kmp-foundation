---
title: "Quality Rules (Konsist)"
description: "Architecture and convention enforcement via :quality:rules and Konsist inside qualityCheck."
category: "features"
tags:
  - "quality"
  - "konsist"
  - "architecture"
updated: "2026-12-11"
---

## Quality Rules (Konsist)

The `:quality:rules` module enforces architectural invariants across the monorepo using
[Konsist](https://docs.konsist.lemonappdev.com/).

## What is checked

- Package and module boundary conventions across published KMP and JVM libraries.
- Naming, visibility (`explicitApi()`), and annotation hygiene.
- Internal packaging helpers used by KryptoStore publication tests (not part of the published
  `:testing` artifact).

## How it runs

Konsist suites live under `:quality:rules` and are pulled into the root gate via
`./gradlew jvmLibraryTests` (and therefore `qualityCheck` / CI `build`). Do not expect a separate
published Maven coordinate for these rules — they are monorepo-only.

## See also

- [Testing Strategy](../architecture/testing.md)
- [Testing Utilities](testing-utilities.md)
- [Project Conventions](project-conventions.md)
