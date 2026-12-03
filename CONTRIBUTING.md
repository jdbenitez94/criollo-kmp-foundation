# Contributing to Criollo KMP Foundation

Thank you for your interest in contributing!

1. Read the [Contributing Guide](docs/guides/contributing.md) for local setup, Git hooks, quality gates,
   Codacy CLI config, Conventional Commits, and **DCO 1.1** sign-off (`git commit -s`).
2. Follow [Contributing Guide](docs/guides/contributing.md) for commit format, `explicitApi()`, ABI dumps, and **100% LINE+BRANCH+INSTRUCTION** Kover.
3. Prefer the [docs reading order](docs/README.md#reading-order) before changing public contracts.
4. Public APIs need KDoc (enforced by Konsist in `:quality:rules`). Mark unstable cross-module SPI with
   `@InternalCriolloApi` from `:annotations`.
5. Run before opening a PR:

```bash
./gradlew qualityCheck jvmLibraryTests apiCheck koverVerify verifyKlibMetadata
```
