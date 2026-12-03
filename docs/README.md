---
title: "Criollo KMP Foundation Knowledge Base"
description: "Central Map of Content (MOC) for Criollo KMP Foundation architecture, features, guides, ADRs, RFCs, and references."
category: "moc"
tags:
  - "criollo"
  - "kmp"
  - "moc"
updated: "2026-12-01"
---

# Criollo KMP Foundation Knowledge Base

> [!NOTE]
> Central Map of Content (MOC) for `dev.jdbenitez94.criollo`. All documentation follows the [Documentation Standard](standards/documentation-standard.md).

```mermaid
flowchart TD
    MOC["Knowledge Base MOC<br/>(docs/README.md)"]
    MOC --> ARCH["Architecture<br/>(docs/architecture/)"]
    MOC --> FEAT["Features<br/>(docs/features/)"]
    MOC --> GUIDE["Guides<br/>(docs/guides/)"]
    MOC --> REF["Reference<br/>(docs/reference/)"]
    MOC --> ADR["ADRs<br/>(docs/adr/)"]
    MOC --> RFC["RFCs<br/>(docs/rfc/)"]
    MOC --> CANVAS["Canvas Maps<br/>(docs/canvas/)"]
    MOC --> STD["Standards<br/>(docs/standards/)"]
```

## Architecture

- [Core Architecture](architecture/core.md) — 4 monorepo planes, KMP targets, `explicitApi()`, ABI validation, KLIB defense
- [KryptoStore Architecture](architecture/kryptostore-architecture.md) — 6-module encrypted storage stack, envelope format, corruption policy
- [Testing Architecture](architecture/testing.md) — JUnit 5 `@Tag` routing, `TestingConventionsPlugin`, 100% LINE+BRANCH Kover gate
- [Testing Inventory](architecture/testing-inventory.md) — Local module × platform matrix **and** default PR CI coverage
- [Repository Structure](architecture/repository-structure.md) — Generated directory tree snapshot

## Features

- [Managed Tasks (`TaskScope`)](features/managed-tasks.md) — Keyed coroutine policies (`SkipIfActive`, `ReplaceActive`, `Debounce`)
- [Outcome & Loadable](features/outcome-and-loadable.md) — `Outcome<T>`, `asOutcome()`, `kotlin.Result.toOutcome()`, `Loadable<T>`
- [Runtime & Retry](features/runtime-retry.md) — `retryWithBackoff`, `RetryPolicy`, `runCatchingCancellable`
- [KryptoStore Crypto](features/kryptostore-crypto.md) — Tink, Android Keystore, iOS Keychain, WebCrypto, key rotation
- [KryptoStore Migration](features/kryptostore-migration.md) — Plaintext opt-in + `LegacyAeadMigration` (ESP/`third-party` are app-owned)
- [UI Utilities](features/ui-color-utilities.md) — Color CSS/ARGB helpers, `WindowSizeClass`, system bars, theme/splash bootstrap
- [Testing Utilities](features/testing-utilities.md) — `MainTestDispatcherExtension`, `TestTags`, packaging assertions
- [Project Conventions](features/project-conventions.md) — `ProjectConventionsPlugin` and `TestingConventionsPlugin`

## Guides

- [Quick Start](guides/quick-start.md) — BOM setup and minimal usage
- [JS & Wasm](guides/js-and-wasm.md) — Karma Chrome Headless, IndexedDB, WebCrypto
- [Adding a Module](guides/adding-a-module.md) — Checklist for new KMP/JVM artifacts
- [Publishing](guides/publishing.md) — Maven Central Portal, GPG signing, Apple targets
- [Contributing](guides/contributing.md) — Git hooks, quality gates, Conventional Commits
- [Scripts & Tooling](guides/scripts-and-tooling.md) — `localCloudParity`, `syncObsidianDocsFilter`, `scripts/*`

## Reference

- [Artifact Matrix](reference/artifact-matrix.md) — All 16 Maven coordinates under `dev.jdbenitez94.criollo`
- [API Reference](reference/api-reference.md) — Branded Dokka v2 HTML documentation
- [KryptoStore Spec](reference/kryptostore-spec.md) — Distilled SDD+TDD specification and G1–G10 checklist

## ADRs & RFCs

- [ADR 0001: Domain Migration & `Outcome` Rename](adr/0001-domain-migration-and-outcome-rename.md)
- [ADR 0002: KryptoStore Envelope Encryption & Key Rotation](adr/0002-kryptostore-envelope-encryption-and-key-rotation.md)
- [ADR 0003: JUnit 5 Test Tags & Project Conventions](adr/0003-junit5-test-tags-and-project-conventions.md)
- [RFC 0001: KryptoStore Multiplatform Storage](rfc/0001-kryptostore-multiplatform-storage.md)

## Reading order

### Library consumers

1. [Quick Start](guides/quick-start.md)
2. Feature deep-dives under [features/](features/) for the modules you depend on
3. [Artifact Matrix](reference/artifact-matrix.md) + [API Reference](reference/api-reference.md)

### Contributors

1. [Contributing](guides/contributing.md) + root [AGENTS.md](../AGENTS.md)
2. [Testing Architecture](architecture/testing.md) + [Testing Inventory](architecture/testing-inventory.md)
3. [Adding a Module](guides/adding-a-module.md) + [Documentation Standard](standards/documentation-standard.md)
4. ADRs / RFCs before changing contracts
