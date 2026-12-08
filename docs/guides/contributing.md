---
title: "Contributing"
description: "Local prerequisites, Git hooks, quality gates, Conventional Commits, and PR workflow."
category: "guides"
tags:
  - "guides"
  - "contributing"
  - "git-hooks"
  - "quality"
updated: "2026-12-01"
---

## Contributing

Thank you for contributing to Criollo KMP Foundation. Every pull request is validated against strict compiler, ABI, coverage, and static-analysis gates.

## Licensing & Contributions

Criollo KMP Foundation is licensed under the **Apache License, Version 2.0** (see `LICENSE` and `NOTICE` in the repository root).

- **Inbound = Outbound (Apache 2.0 Section 5):** Any contribution intentionally submitted for inclusion is licensed under the Apache License, Version 2.0, without any additional
  terms or conditions.
- **Developer Certificate of Origin (DCO 1.1):** By submitting a pull request, you certify that you have the right to submit the code under the Apache License 2.0.
  Sign off every commit with `git commit -s` (adds `Signed-off-by: Your Name <you@example.com>`). The repository enables `web_commit_signoff_required` on GitHub.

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

- **`pre-commit`:** Runs `ktlintFormat` (re-staging formatted Kotlin files), `ktlintCheck`, `detekt`, and `syncObsidianDocsFilter` when Markdown files are staged.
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

## `dev` tip sync (maintainers)

After each push to `main`, [`sync-dev-to-main.yml`](../../.github/workflows/sync-dev-to-main.yml)
force-aligns `origin/dev` to the same commit. It uses deploy key **`dev-tip-sync`** (write access to
this repo only) stored as `DEV_SYNC_SSH_KEY`, with **ruleset Deploy Key bypass** so protected `dev`
can be updated. The key must not be reused elsewhere; rotate by revoking the deployment key on GitHub,
adding a new key pair, and updating the secret. Long-term direction is a dedicated GitHub App
instead of a deployment key.

## Commit Conventions

All commits must follow **Conventional Commits** with imperative, present-tense verbs and no `Co-authored-by` trailers:

| Type                    | When to use                                 |
| :---------------------- | :------------------------------------------ |
| `feat(scope): ...`      | New public API or capability                |
| `fix(scope): ...`       | Bug fix                                     |
| `refactor(scope)!: ...` | Breaking or non-functional code restructure |
| `docs: ...`             | Documentation or Obsidian vault updates     |
| `test(scope): ...`      | Test additions or coverage improvements     |
| `build(scope): ...`     | Gradle, build-logic, or dependency updates  |
| `ci: ...`               | GitHub Actions workflows                    |
| `chore(scope): ...`     | Maintenance tasks                           |

Keep the subject line under **100 characters**.

## Merging to `main`

PRs into `main` are **squash-only**. The squash commit uses the **PR title** as the subject and
the **PR body** as the commit message (`PR_TITLE` / `PR_BODY` repo settings). That squash commit is
what [release-please](../../.github/workflows/release-please.yml) scans on `main`.

- Prefer a Conventional Commits title (`feat` / `fix` when a Maven Central release is intended;
  bare `chore:` will not open a release under the current release-please config).
- Keep a curated `## Summary` in the PR body (product/platform impact, not CI retry noise).
- To force a version, add a `Release-As: x.y.z` footer in the PR body / squash message when needed.
- Optional AI assist (off by default): when repository variable `SUGGEST_SQUASH_ENABLED=true` and
  secret `GEMINI_API_KEY` (Google AI Studio) are set, comment **`/suggest-squash`** on the PR for a
  proposed title/body, then **`/accept-squash-message`** to apply them. See
  [`.github/workflows/README.md`](../../.github/workflows/README.md).
