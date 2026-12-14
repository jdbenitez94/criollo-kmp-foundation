---
title: "Publishing"
description: "Multi-destination release publish (Sonatype, GitHub Packages, JitPack), GPG signing, and local verification."
category: "guides"
tags:
  - "guides"
  - "publishing"
  - "maven-central"
  - "github-packages"
  - "jitpack"
updated: "2026-12-13"
---

## Publishing

Library coordinates stay **`dev.jdbenitez94.criollo`** (Apache License 2.0) for Sonatype and GitHub Packages.
JitPack uses GitHub coordinates (`com.github.jdbenitez94:criollo-kmp-foundation`).

- **Local unsigned publish:** `./gradlew publishToMavenLocal -Psigning.required=false`
- **Local bundle assertion:** `RELEASE_VERSION=… ./scripts/maven-central/assert-local-bundle.sh`
- **Apple targets:** CI enforces `-Pcriollo.requireAppleTargets=true` on macOS so iOS variants are never omitted.
- **Releases:** promote `dev` → `release` → Release Please → tag `vX.Y.Z` + GitHub Release + `support/X.Y.Z` + sync `main`/`dev` → [`publish-release.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/publish-release.yml) with **per-destination flags**.
- **SNAPSHOTs:** `publish-snapshots.yml` on `*_snapshot` (Sonatype snapshots only).

## Destinations (flags)

After a cut, [`publish-release.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/publish-release.yml) starts up to three jobs. Each has its own GitHub Environment — **Approve only the ones you want**; Reject/cancel the rest (e.g. skip Sonatype when the org monthly file quota is exhausted).

| Flag | Environment | What it does |
| :--- | :---------- | :----------- |
| `publish_sonatype` | `maven-central` | Portal zip upload + Central verify |
| `publish_github_packages` | `github-packages` | `publishAllPublicationsToGithubPackagesRepository` |
| `publish_jitpack` | `jitpack` | Trigger JitPack build for the tag (public repo) |

Manual re-publish: Actions → **Publish Release** → Run workflow (no inputs; uses latest `v*` tag).
Approve only the Environments you want (`maven-central` / `github-packages` / `jitpack`).

### Consumers

**Sonatype / GitHub Packages** (same groupId):

```kotlin
implementation("dev.jdbenitez94.criollo:bom:<version>")
```

GitHub Packages also needs:

```kotlin
repositories {
    maven {
        url = uri("https://maven.pkg.github.com/jdbenitez94/criollo-kmp-foundation")
        credentials {
            username = providers.gradleProperty("gpr.user").orElse(System.getenv("GITHUB_ACTOR") ?: "")
            password = providers.gradleProperty("gpr.key").orElse(System.getenv("GITHUB_TOKEN") ?: "")
        }
    }
}
```

**JitPack** (builds from the Git tag; Apple/KMP coverage depends on JitPack’s Linux builders — prefer Packages/Central for full multiplatform):

```kotlin
repositories { maven("https://jitpack.io") }
implementation("com.github.jdbenitez94:criollo-kmp-foundation:TagOrVersion")
```

## GitHub Environments (maintainers)

| Environment | When |
| :---------- | :--- |
| `maven-central` | Sonatype release publish — **Required reviewers** |
| `github-packages` | GitHub Packages release publish — **Required reviewers** (recommended) |
| `jitpack` | JitPack trigger — **Required reviewers** (recommended) |
| `snapshots` | Sonatype SNAPSHOTs — unattended |
| `github-pages` | Docs deploy from `main` |

Create **`github-packages`** and **`jitpack`** under Settings → Environments (same reviewer pattern as `maven-central`). Signing + Portal secrets stay at repository or environment scope.

See also [`.github/workflows/README.md`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/README.md) and [SECURITY.md](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/SECURITY.md).
