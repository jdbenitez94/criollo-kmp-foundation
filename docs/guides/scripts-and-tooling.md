---
title: "Scripts and Tooling"
description: "CLI reference for localCloudParity, syncObsidianDocsFilter, and scripts/*."
category: "guides"
tags:
  - "guides"
  - "tooling"
  - "scripts"
updated: "2026-12-01"
---

## Scripts and Tooling

| Command / Script                                                        | Purpose                                                 |
| :---------------------------------------------------------------------- | :------------------------------------------------------ |
| `./gradlew localCloudParity`                                            | Runs `markdownlint-cli2` + `jscpd` locally              |
| `./gradlew syncObsidianDocsFilter`                                      | Syncs `.vault/` symlinks and Obsidian CSS folder filter |
| `./scripts/project-tree.sh 5 docs/architecture/repository-structure.md` | Regenerates repository tree snapshot                    |
| `./scripts/maven-central/assert-local-bundle.sh`                        | Verifies local Central Portal bundle completeness       |
