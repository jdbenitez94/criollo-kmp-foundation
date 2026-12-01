---
title: "Publishing"
description: "Maven Central Portal publishing, GPG signing, Apple KMP targets, and local mavenLocal verification."
category: "guides"
tags:
  - "guides"
  - "publishing"
  - "maven-central"
updated: "2026-12-01"
---

# Publishing

Artifacts publish under **`dev.jdbenitez94.criollo`** to Sonatype Central Portal under the
**Apache License 2.0** (POM + `META-INF/LICENSE.txt` / `NOTICE.txt` in jars; parity with `saveable`).

- **Local unsigned publish:** `./gradlew publishToMavenLocal -Psigning.required=false`
- **Local bundle assertion:** `./scripts/maven-central/assert-local-bundle.sh`
- **Apple targets:** CI enforces `-Pcriollo.requireAppleTargets=true` on macOS runners so `iosArm64` and `iosSimulatorArm64` variants are never omitted.
- **Releases:** `release-please` on `main` → tag `vX.Y.Z` → `publish-maven-central.yml` on macOS.
- **SNAPSHOTs:** `publish-snapshots.yml` on `*_snapshot` branches (not automatic from every `dev` push). Early integration only — not production.

See also [`.github/workflows/README.md`](../../.github/workflows/README.md) and [SECURITY.md](../../SECURITY.md).
