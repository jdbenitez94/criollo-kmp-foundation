---
title: "Scripts and Tooling"
description: "CLI reference for localCloudParity, syncObsidianDocsFilter, and scripts/*."
category: "guides"
tags:
  - "guides"
  - "tooling"
  - "scripts"
updated: "2026-12-11"
---

## Scripts and Tooling

| Command / Script                                          | Purpose                                                              |
| :-------------------------------------------------------- | :------------------------------------------------------------------- |
| `./gradlew localCloudParity`                              | Runs `markdownlint-cli2` + `jscpd` locally                           |
| `./gradlew syncObsidianDocsFilter`                        | Syncs `.vault/` symlinks and Obsidian CSS folder filter              |
| `./scripts/project-tree.sh 5 docs/architecture/…`         | Regenerates repository tree snapshot                                 |
| `./scripts/normalize-changelog-blanks.py`                 | Normalizes blank lines in `CHANGELOG.md`                             |
| `./scripts/suggest-squash-message.py`                     | Suggests a Conventional Commits squash title                         |
| `./scripts/codacy-report.sh`                              | Downloads / summarizes Codacy analysis locally                       |
| `./scripts/ci-clear-detekt-cache.sh`                      | Clears Gradle detekt module caches after Central 429s                |
| `./scripts/ci-prefetch-detekt.sh`                         | Prefetches detekt plugin into `~/.m2` before the build               |
| `./scripts/ci-prefetch-build-logic-plugins.sh`            | Prefetches build-logic plugin POMs into `~/.m2`                      |
| `./scripts/ci-resolve-build-logic-plugins.sh`             | Resolves build-logic plugins with Portal/mirror fallbacks            |
| `./scripts/ci-connected-android-device-test.sh`            | Runs connected Android instrumentation tests on CI                   |
| `./scripts/maven-central/assert-common.sh`                | Shared helpers for Maven Central assert scripts                      |
| `./scripts/maven-central/assert-local-bundle.sh`          | Verifies local Central Portal bundle completeness                    |
| `./scripts/maven-central/expected-release-artifacts.txt`  | Canonical list of expected Central release paths                     |
| `./scripts/maven-central/upload-bundle-to-portal.sh`      | Uploads a local publishing bundle to Central Portal                  |
| `./scripts/maven-central/finalize-portal-deployment.sh`   | Finalizes / publishes a Portal deployment                            |
| `./scripts/maven-central/head-url.sh`                     | HEAD-checks one URL; prints it when the response is not HTTP 200     |
| `./scripts/maven-central/verify-release-on-central.sh`    | Polls Maven Central until all expected release files are present     |
