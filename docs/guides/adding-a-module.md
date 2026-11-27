---
title: "Adding a Module"
description: "Checklist for adding a new KMP or JVM artifact to criollo-kmp-foundation."
category: "guides"
tags:
  - "guides"
  - "modules"
  - "build-logic"
updated: "2026-11-27"
---

# Adding a Module

1. Create `<module>/build.gradle.kts` applying `criollo.kmp-library` (or `org.jetbrains.kotlin.jvm` + `criollo.maven-publish` for JVM-only tooling).
2. Register `include(":<module>")` in `settings.gradle.kts`.
3. Add `Artifacts.*` and `Namespaces.*` entries in `ProjectConfig.kt`.
4. Add the module to `bom/build.gradle.kts`, `CriolloKoverPolicy.kt`, `RootPlugin.kt` (`dokka`, `jvmLibraryTests`, `publishToMavenLocal`), and `scripts/maven-central/expected-release-artifacts.txt`.
5. Run `./gradlew apiDump qualityCheck jvmLibraryTests koverVerify verifyKlibMetadata`.
