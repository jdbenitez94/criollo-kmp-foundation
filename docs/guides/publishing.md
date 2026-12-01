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

## GitHub Environments (maintainers)

Release and snapshot publishes run through reusable [`publish-maven-central.yml`](../../.github/workflows/publish-maven-central.yml), which targets GitHub Environments:

| Environment | When |
| :--- | :--- |
| `maven-central` | Release tags / release-please (`snapshot: false`) |
| `snapshots` | `*_snapshot` branches and snapshot `workflow_dispatch` |
| `github-pages` | Docs deploy from `main` ([`docs.yml`](../../.github/workflows/docs.yml)) |

Repository Environments **`maven-central`** and **`snapshots`** must exist (Settings → Environments). Configure **required reviewers** on those environments so publish jobs wait for approval before signing credentials are used. Prefer short-lived Central Portal user tokens for `OSSRH_USERNAME` / `OSSRH_PASSWORD`; map signing and Portal secrets at **repository** or **environment** scope consistent with your rotation policy.

Publish workflows do **not** read maintainer playbook files under `docs/owner/` (local-only).

See also [`.github/workflows/README.md`](../../.github/workflows/README.md) and [SECURITY.md](../../SECURITY.md).
