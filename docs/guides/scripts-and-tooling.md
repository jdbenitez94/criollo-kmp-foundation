---
title: "Scripts and Tooling"
description: "CLI reference for localCloudParity, syncObsidianDocsFilter, and scripts/*."
category: "guides"
tags:
  - "guides"
  - "tooling"
  - "scripts"
updated: "2026-11-27"
---

# Scripts and Tooling

| Command / Script | Purpose |
| :--- | :--- |
| `./gradlew localCloudParity` | Runs `markdownlint-cli2` + `jscpd` locally |
| `./gradlew syncObsidianDocsFilter` | Syncs `.vault/` symlinks and Obsidian CSS folder filter |
| `./scripts/project-tree.sh 5 docs/architecture/repository-structure.md` | Regenerates repository tree snapshot |
| `./scripts/generate-pgp-key.sh` | Generates RSA-4096 PGP key, updates `local.properties`, and syncs GitHub secrets |
| `./scripts/revoke-pgp-key.sh <KEY_ID> [reason]` | Revokes a compromised/retired PGP key on keyservers and cleans local state |
| `./scripts/setup-github-secrets.sh` | Populates `local.properties` and syncs GitHub Actions secrets via `gh` |
| `./scripts/maven-central/assert-local-bundle.sh` | Verifies local Central Portal bundle completeness |
