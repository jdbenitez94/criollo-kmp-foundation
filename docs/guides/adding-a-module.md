---
title: "Adding a Module"
description: "Checklist for adding a new KMP or JVM artifact to criollo-kmp-foundation."
category: "guides"
tags:
  - "guides"
  - "modules"
  - "build-logic"
updated: "2026-12-01"
---

## Adding a Module

1. Create `<module>/build.gradle.kts` applying `criollo.kmp-library` (or `criollo.compose-library` for Compose Multiplatform libraries like `:coroutines:compose` / `:ui`, or
  `org.jetbrains.kotlin.jvm` + `criollo.maven-publish` for JVM-only tooling).
2. Register `include(":<module>")` in `settings.gradle.kts`.
3. Add `Artifacts.*` and `Namespaces.*` entries in `ProjectConfig.kt`.
4. Add the module to `bom/build.gradle.kts`, `CriolloKoverPolicy.kt`, `RootPlugin.kt` (`dokka`, `jvmLibraryTests`, `publishToMavenLocal`), and
  `scripts/maven-central/expected-release-artifacts.txt`.
5. Run `./gradlew apiDump qualityCheck jvmLibraryTests koverVerify verifyKlibMetadata` — libraries must hit **100% LINE + BRANCH + INSTRUCTION**.
6. Update [Artifact Matrix](../reference/artifact-matrix.md), [Testing Inventory](../architecture/testing-inventory.md), and the root README artifacts table.
7. Follow the [Documentation Standard](../standards/documentation-standard.md) (frontmatter + Diátaxis home for the feature).
