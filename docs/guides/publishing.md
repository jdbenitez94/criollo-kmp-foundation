---
title: "Publishing"
description: "Maven Central Portal publishing, GPG signing, Apple KMP targets, and local mavenLocal verification."
category: "guides"
tags:
  - "guides"
  - "publishing"
  - "maven-central"
updated: "2026-11-27"
---

# Publishing

Artifacts publish under **`dev.jdbenitez94.criollo`** to Sonatype Central Portal.

- **Local unsigned publish:** `./gradlew publishToMavenLocal -Psigning.required=false`
- **Local bundle assertion:** `./scripts/maven-central/assert-local-bundle.sh`
- **Apple targets:** CI enforces `-Pcriollo.requireAppleTargets=true` on macOS runners so `iosArm64` and `iosSimulatorArm64` variants are never omitted.
