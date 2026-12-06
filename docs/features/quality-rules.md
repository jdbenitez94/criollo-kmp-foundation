---
title: "Quality Rules (Konsist)"
description: "Architecture and convention enforcement via :quality:rules and Konsist inside qualityCheck."
category: "features"
tags:
  - "quality"
  - "konsist"
  - "architecture"
updated: "2026-12-03"
---

## Quality Rules (Konsist)

The `:quality:rules` module enforces architectural invariants across the monorepo using
[Konsist](https://docs.konsist.lemonappdev.com/).

## What is checked

- Package and module boundary conventions across published KMP and JVM libraries.
- Naming, visibility (`explicitApi()`), and annotation hygiene.
- Executed automatically as part of `./gradlew qualityCheck` and `./gradlew jvmLibraryTests`.

## See also

- [Testing Strategy](../architecture/testing.md)
- [Project Conventions](project-conventions.md)
