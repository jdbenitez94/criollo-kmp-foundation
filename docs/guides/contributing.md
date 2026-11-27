---
title: "Contributing"
description: "Git hooks, quality gates, Conventional Commits, and PR checklist."
category: "guides"
tags:
  - "guides"
  - "contributing"
  - "git-hooks"
updated: "2026-11-27"
---

# Contributing

## Local Hooks

```bash
./gradlew installGitHooks
```

Configures `core.hooksPath=gradle/hooks` and `git config alias.pr '!./bin/pr'`.

## Commit Conventions

Use **Conventional Commits** (`feat(scope): ...`, `fix(scope): ...`, `refactor!: ...`) with imperative present-tense verbs and no `Co-authored-by` trailers.

## Pre-PR Verification

```bash
./gradlew qualityCheck jvmLibraryTests apiCheck koverVerify verifyKlibMetadata --configuration-cache --configuration-cache-problems=fail
```
