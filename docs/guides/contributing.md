---
title: "Contributing"
description: "Local prerequisites, Git hooks, quality gates, Conventional Commits, and PR workflow."
category: "guides"
tags:
  - "guides"
  - "contributing"
  - "git-hooks"
  - "quality"
updated: "2026-12-11"
---

## Contributing

Thank you for contributing to Criollo KMP Foundation. Every pull request is validated against strict compiler, ABI, coverage, and static-analysis gates.

## Licensing & Contributions

Criollo KMP Foundation is licensed under the **Apache License, Version 2.0** (see `LICENSE` and `NOTICE` in the repository root).

- **Inbound = Outbound (Apache 2.0 Section 5):** Any contribution intentionally submitted for inclusion is licensed under the Apache License, Version 2.0, without any additional
  terms or conditions.
- **Developer Certificate of Origin (DCO 1.1):** By submitting a pull request, you certify that you have the right to submit the code under the Apache License 2.0.
  Sign off every commit with `git commit -s` (adds `Signed-off-by: Your Name <you@example.com>`).
  The repository enables `web_commit_signoff_required` on GitHub, and CI runs the
  [`probot/dco`](https://github.com/probot/dco) check on pull requests (see `.github/workflows/dco.yml`).
  Do not add `Co-authored-by` / AI attribution trailers to commits.

## Prerequisites

- **JDK 21 (Temurin):** Required for Gradle JVM (`-XX:+UseZGC`) and Kotlin/JVM toolchains.
- **Android SDK:** Configure `sdk.dir` in gitignored `local.properties` (see `local.properties.example`) or set `ANDROID_HOME`.
- **Node.js 24 & Yarn 1.22.22:** Required for JS/Wasm targets and `localCloudParity` (`markdownlint-cli2` / `jscpd`).
- **Xcode (macOS only):** Required when building/testing `iosArm64` and `iosSimulatorArm64` targets.
- **Codacy CLI (optional):** Repo ships `.codacy/cli.sh` + `.codacy/codacy.yaml` so local analysis matches contributor tooling. Config only — no committed baseline.

## Local Git Hooks

Install the repository hooks once per clone:

```bash
./gradlew installGitHooks
```

This sets `core.hooksPath=gradle/hooks` and configures a local alias `git pr` → `./bin/pr`:

- **`pre-commit`:** Runs `ktlintFormat` (re-staging formatted Kotlin files), `ktlintCheck`, `detekt`, and docs symlink sync when Markdown files are staged.
- **`pre-push`:** Runs `qualityCheck` and `jvmLibraryTests`.

## Quality Gates

Run the full local verification suite before opening a PR:

```bash
./gradlew qualityCheck jvmLibraryTests apiCheck koverVerify verifyKlibMetadata --configuration-cache --configuration-cache-problems=fail
./gradlew :project-conventions:check
./gradlew checkKotlinYarnLocks --no-configuration-cache
```

If you modify any public API:

```bash
./gradlew apiDump
```

## Supply chain verification

- **Gradle Wrapper:** `gradle/wrapper/gradle-wrapper.properties` pins `distributionSha256Sum`;
  `gradle/wrapper/gradle-wrapper.jar.sha256` records the wrapper JAR. CI verifies the JAR before any
  Gradle run (composite `setup-gradle-ci`).
- **Dependencies:** `gradle/verification-metadata.xml` enables Gradle dependency verification
  (SHA-256). Any `./gradlew` resolve fails on checksum mismatch — including CI.
- **Regenerate metadata** after dependency or repository changes:

  ```bash
  ./gradlew --write-verification-metadata sha256 help --no-configuration-cache
  ```

  Commit the updated `gradle/verification-metadata.xml` with the dependency change.

## Release & branch sync (maintainers)

Criollo KMP Foundation uses a **Gitflow-Linear** release flow (`dev` → `release` → `main`):

1. Feature PRs target `dev` (using **Squash and merge** with Conventional Commits).
2. To cut a release, promote `dev` → `release` via PR using **Rebase and merge** (preserving linear history and all Conventional Commits).
3. [`release-please.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/release-please.yml) runs on `release`, verifies `origin/main` ancestry, and opens the release PR.
4. Merging the Release Please PR creates tag `vX.Y.Z`, creates a `support/X.Y.Z` maintenance branch from the tag, and calls [`sync-dev-to-main.yml`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/sync-dev-to-main.yml) to fast-forward `origin/main` and level `origin/dev` (or open a `sync/release-X.Y.Z -> dev` PR if `dev` advanced).
   `sync-dev-to-main.yml` uses deploy key **`dev-tip-sync`** (`DEV_SYNC_SSH_KEY`, with **ruleset Deploy Key bypass**). Do not reuse this key elsewhere.

## Commit Conventions

All commits must follow **Conventional Commits** with imperative, present-tense verbs and no `Co-authored-by` trailers:

| Type                    | When to use                                 |
| :---------------------- | :------------------------------------------ |
| `feat(scope): ...`      | New public API or capability                |
| `fix(scope): ...`       | Bug fix                                     |
| `refactor(scope)!: ...` | Breaking or non-functional code restructure |
| `docs: ...`             | Documentation updates                       |
| `test(scope): ...`      | Test additions or coverage improvements     |
| `build(scope): ...`     | Gradle, build-logic, or dependency updates  |
| `ci: ...`               | GitHub Actions workflows                    |
| `chore(scope): ...`     | Maintenance tasks                           |

Release Please bumps versions from commit **types** (`feat` / `fix` / `perf` / `!`), not scopes.
Prefer `chore(ci): …` or `ci: …` for workflow-only changes — **`fix(ci):` opens a patch release and Maven publish lane**.

Keep the subject line under **100 characters**.

## Merging to `dev` & `release`

- **PRs into `dev`:** Allow **Squash and merge** (or **Rebase and merge**). Keep a Conventional Commits title (`feat` / `fix` when a Maven Central release is intended) and a curated `## Summary` in the PR body.
- **PRs into `release` (and `main`):** Restricted to **Rebase and merge** only so `origin/main` remains an ancestor of `origin/release` and Release Please scans every Conventional Commit.
  The Gate / Docs / CodeQL run on the **promote PR**; merging into `release` does **not** re-run that Gate on push
  (`release-please.yml` + publish own the branch tip).
- To force a version, add a `Release-As: x.y.z` footer in the commit/PR body when needed.
- Optional maintainer squash-message assist (off by default) is documented in
  [`.github/workflows/README.md`](https://github.com/jdbenitez94/criollo-kmp-foundation/blob/main/.github/workflows/README.md) — not part of the consumer docs surface.
