---
title: "Publishing"
description: "Maven Central Portal publishing, GPG signing, Apple KMP targets, and local mavenLocal verification."
category: "guides"
tags:
  - "guides"
  - "publishing"
  - "maven-central"
updated: "2026-12-11"
---

## Publishing

Artifacts publish under **`dev.jdbenitez94.criollo`** to Sonatype Central Portal under the
**Apache License 2.0** (POM + `META-INF/LICENSE.txt` / `NOTICE.txt` in jars).

- **Local unsigned publish:** `./gradlew publishToMavenLocal -Psigning.required=false`
- **Local bundle assertion:** `RELEASE_VERSION=… ./scripts/maven-central/assert-local-bundle.sh`
  (expects `.pom`, main `.jar` / `.aar` / `.klib`, `-sources.jar`, `-javadoc.jar` or
  `-metadata.jar` where Central publishes them, `.module`, and matching `.asc` signatures).
- **Javadoc jars on KMP roots/JVM:** empty classifier jars are intentional Portal placeholders;
  Apple/JS/Wasm platform publications ship `-metadata.jar` or `.klib` instead of javadoc.
- **Apple targets:** CI enforces `-Pcriollo.requireAppleTargets=true` on macOS runners so `iosArm64` and `iosSimulatorArm64` variants are never omitted.
- **Releases:** promote `dev` → `release` (Rebase and merge) → `release-please` on `release` → tag `vX.Y.Z` + GitHub Release (with CycloneDX SBOM) + `support/X.Y.Z` maintenance branch + fast-forward `main` & sync `dev` → `publish-maven-central.yml`
  on macOS enters **Waiting** until a maintainer **Approves** the `maven-central` Environment
  deployment, then Portal upload + verify run.
- **SNAPSHOTs:** `publish-snapshots.yml` on `*_snapshot` branches (not automatic from
  every `dev` push). Early integration only — not production. Snapshot publishes are
  **not** gated by required reviewers.

## GitHub Environments (maintainers)

Release and snapshot publishes run through reusable [`publish-maven-central.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/publish-maven-central.yml), which targets GitHub Environments:

| Environment     | When                                                                                                                               |
| :-------------- | :--------------------------------------------------------------------------------------------------------------------------------- |
| `maven-central` | Release tags / release-please (`snapshot: false`) — **Required reviewers** (Approve deployment)                                    |
| `snapshots`     | `*_snapshot` branches and snapshot `workflow_dispatch` — unattended                                                                |
| `github-pages`  | Docs deploy from `main` ([`docs.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/docs.yml)) |

Repository Environments **`maven-central`** and **`snapshots`** must exist
(Settings → Environments). **`maven-central`** uses Required reviewers so the publish job waits for
an explicit **Approve** (or Reject) after the tag/Release exists. Do **not** put the same gate on
`snapshots`. Prefer short-lived Central Portal user tokens for `OSSRH_USERNAME` / `OSSRH_PASSWORD`;
map signing and Portal secrets at **repository** or **environment** scope consistent with your
rotation policy. Reject cancels that publish attempt; retry via re-run or the tag/`release.yml` path.

Publish workflows run self-contained from repository scripts and CI secrets.

See also [`.github/workflows/README.md`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/README.md) and [SECURITY.md](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/SECURITY.md).
