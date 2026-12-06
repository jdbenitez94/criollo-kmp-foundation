---
title: "Monorepo Repository Structure"
description: "Directory tree snapshot of the criollo-kmp-foundation monorepo aligned with .gitignore exclusions."
category: "architecture"
tags:
  - "criollo-kmp-foundation"
  - "architecture"
  - "repository"
  - "structure"
updated: "2026-12-01"
---

## Monorepo Repository Structure

Generated snapshot (depth=5) via `scripts/project-tree.sh`. Regenerate after large tree moves.

```text
.
├── assets
│   ├── icon.svg
│   └── logo.svg
├── bin
│   └── pr
├── bom
│   └── build.gradle.kts
├── build-logic
│   ├── convention
│   │   ├── src
│   │   │   └── main
│   │   │       └── kotlin
│   │   └── build.gradle.kts
│   ├── README.md
│   ├── gradle.properties
│   └── settings.gradle.kts
├── config
│   ├── detekt
│   │   ├── README.md
│   │   ├── baseline.xml
│   │   ├── detekt-v2.yml
│   │   └── detekt.yml
│   ├── dokka
│   │   ├── logo-icon.svg
│   │   ├── logo-styles.css
│   │   └── module-docs.md
│   ├── kover
│   │   └── README.md
│   ├── owasp
│   │   ├── README.md
│   │   └── suppressions.xml
│   ├── README.md
│   └── public-key.asc
├── coroutines
│   ├── api
│   │   ├── android
│   │   │   └── coroutines.api
│   │   ├── jvm
│   │   │   └── coroutines.api
│   │   └── coroutines.klib.api
│   ├── compose
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── compose.api
│   │   │   ├── jvm
│   │   │   │   └── compose.api
│   │   │   └── compose.klib.api
│   │   ├── src
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   └── jvmTest
│   │   │       └── kotlin
│   │   ├── webpack.config.d
│   │   │   └── resolve-fallback.js
│   │   └── build.gradle.kts
│   ├── src
│   │   ├── androidMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── commonMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── iosMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jsMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jvmMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jvmTest
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── wasmJsMain
│   │       └── kotlin
│   │           └── dev
│   ├── viewmodel
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── viewmodel.api
│   │   │   ├── jvm
│   │   │   │   └── viewmodel.api
│   │   │   └── viewmodel.klib.api
│   │   ├── src
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   └── jvmTest
│   │   │       └── kotlin
│   │   ├── webpack.config.d
│   │   │   └── resolve-fallback.js
│   │   └── build.gradle.kts
│   ├── webpack.config.d
│   │   └── resolve-fallback.js
│   └── build.gradle.kts
├── docs
│   ├── adr
│   │   ├── 0001-domain-migration-and-outcome-rename.md
│   │   ├── 0002-kryptostore-envelope-encryption-and-key-rotation.md
│   │   └── 0003-junit5-test-tags-and-project-conventions.md
│   ├── architecture
│   │   ├── core.md
│   │   ├── kryptostore-architecture.md
│   │   ├── repository-structure.md
│   │   ├── testing-inventory.md
│   │   └── testing.md
│   ├── canvas
│   │   ├── 01-monorepo-architecture.canvas
│   │   ├── 02-kryptostore-crypto-and-storage.canvas
│   │   └── 03-coroutines-outcome-runtime.canvas
│   ├── features
│   │   ├── kryptostore-crypto.md
│   │   ├── kryptostore-migration.md
│   │   ├── managed-tasks.md
│   │   ├── outcome-and-loadable.md
│   │   ├── project-conventions.md
│   │   ├── runtime-retry.md
│   │   └── testing-utilities.md
│   ├── guides
│   │   ├── adding-a-module.md
│   │   ├── contributing.md
│   │   ├── js-and-wasm.md
│   │   ├── publishing.md
│   │   ├── quick-start.md
│   │   └── scripts-and-tooling.md
│   ├── reference
│   │   ├── api-reference.md
│   │   ├── artifact-matrix.md
│   │   └── kryptostore-spec.md
│   ├── rfc
│   │   └── 0001-kryptostore-multiplatform-storage.md
│   ├── standards
│   │   └── documentation-standard.md
│   ├── CNAME
│   ├── README.md
│   └── index.md
├── gradle
│   ├── hooks
│   │   ├── pre-commit
│   │   ├── pre-pr
│   │   └── pre-push
│   ├── wrapper
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   └── libs.versions.toml
├── kryptostore
│   ├── android
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── android.api
│   │   │   ├── jvm
│   │   │   │   └── android.api
│   │   │   └── android.klib.api
│   │   ├── src
│   │   │   ├── androidHostTest
│   │   │   │   └── kotlin
│   │   │   ├── androidMain
│   │   │   │   └── kotlin
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   ├── jvmAndAndroidMain
│   │   │   │   └── kotlin
│   │   │   └── jvmTest
│   │   │       └── kotlin
│   │   └── build.gradle.kts
│   ├── api
│   │   ├── android
│   │   │   └── kryptostore.api
│   │   ├── jvm
│   │   │   └── kryptostore.api
│   │   └── kryptostore.klib.api
│   ├── crypto
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── crypto.api
│   │   │   ├── jvm
│   │   │   │   └── crypto.api
│   │   │   └── crypto.klib.api
│   │   ├── src
│   │   │   ├── androidHostTest
│   │   │   │   └── kotlin
│   │   │   ├── androidMain
│   │   │   │   └── kotlin
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   ├── commonTest
│   │   │   │   └── kotlin
│   │   │   ├── iosMain
│   │   │   │   └── kotlin
│   │   │   ├── jsMain
│   │   │   │   └── kotlin
│   │   │   ├── jsTest
│   │   │   │   └── kotlin
│   │   │   ├── jvmAndAndroidMain
│   │   │   │   └── kotlin
│   │   │   ├── jvmMain
│   │   │   │   └── kotlin
│   │   │   ├── jvmTest
│   │   │   │   └── kotlin
│   │   │   ├── wasmJsMain
│   │   │   │   └── kotlin
│   │   │   └── webMain
│   │   │       ├── kotlin
│   │   │       └── resources
│   │   ├── webpack.config.d
│   │   │   └── resolve-fallback.js
│   │   ├── CRYPTO.md
│   │   └── build.gradle.kts
│   ├── migrate-android
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── migrate-android.api
│   │   │   ├── jvm
│   │   │   │   └── migrate-android.api
│   │   │   └── migrate-android.klib.api
│   │   ├── src
│   │   │   ├── androidMain
│   │   │   │   └── kotlin
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   └── jvmTest
│   │   │       └── kotlin
│   │   └── build.gradle.kts
│   ├── preferences
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── preferences.api
│   │   │   ├── jvm
│   │   │   │   └── preferences.api
│   │   │   └── preferences.klib.api
│   │   ├── src
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   ├── jsTest
│   │   │   │   └── kotlin
│   │   │   ├── jvmTest
│   │   │   │   └── kotlin
│   │   │   ├── nonWebMain
│   │   │   │   └── kotlin
│   │   │   └── webMain
│   │   │       └── kotlin
│   │   ├── webpack.config.d
│   │   │   └── resolve-fallback.js
│   │   └── build.gradle.kts
│   ├── serializers
│   │   ├── api
│   │   │   ├── android
│   │   │   │   └── serializers.api
│   │   │   ├── jvm
│   │   │   │   └── serializers.api
│   │   │   └── serializers.klib.api
│   │   ├── src
│   │   │   ├── androidHostTest
│   │   │   │   └── kotlin
│   │   │   ├── androidMain
│   │   │   │   └── kotlin
│   │   │   ├── commonMain
│   │   │   │   └── kotlin
│   │   │   ├── commonTest
│   │   │   │   └── kotlin
│   │   │   ├── iosMain
│   │   │   │   └── kotlin
│   │   │   ├── jsTest
│   │   │   │   └── kotlin
│   │   │   ├── jvmMain
│   │   │   │   └── kotlin
│   │   │   ├── jvmTest
│   │   │   │   └── kotlin
│   │   │   └── webMain
│   │   │       └── kotlin
│   │   ├── webpack.config.d
│   │   │   └── resolve-fallback.js
│   │   └── build.gradle.kts
│   ├── src
│   │   ├── commonMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jsMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jsTest
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── jvmTest
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── nonWebMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   ├── wasmJsMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── webMain
│   │       ├── kotlin
│   │       │   └── dev
│   │       └── resources
│   │           ├── indexeddb.js
│   │           └── web-utils.js
│   ├── webpack.config.d
│   │   └── resolve-fallback.js
│   ├── README.md
│   └── build.gradle.kts
├── project-conventions
│   ├── api
│   │   └── project-conventions.api
│   ├── src
│   │   ├── main
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── test
│   │       └── kotlin
│   │           └── dev
│   ├── README.md
│   └── build.gradle.kts
├── result
│   ├── api
│   │   ├── android
│   │   │   └── result.api
│   │   ├── jvm
│   │   │   └── result.api
│   │   └── result.klib.api
│   ├── src
│   │   ├── commonMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── jvmTest
│   │       └── kotlin
│   │           └── dev
│   ├── webpack.config.d
│   │   └── resolve-fallback.js
│   └── build.gradle.kts
├── runtime
│   ├── api
│   │   ├── android
│   │   │   └── runtime.api
│   │   ├── jvm
│   │   │   └── runtime.api
│   │   └── runtime.klib.api
│   ├── src
│   │   ├── commonMain
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── jvmTest
│   │       └── kotlin
│   │           └── dev
│   ├── webpack.config.d
│   │   └── resolve-fallback.js
│   └── build.gradle.kts
├── scripts
│   ├── maven-central
│   │   ├── assert-local-bundle.sh
│   │   ├── expected-release-artifacts.txt
│   │   ├── finalize-portal-deployment.sh
│   │   ├── upload-bundle-to-portal.sh
│   │   └── verify-release-on-central.sh
│   ├── codacy-report.sh
│   ├── normalize-changelog-blanks.py
│   └── project-tree.sh
├── testing
│   ├── api
│   │   └── testing.api
│   ├── src
│   │   ├── main
│   │   │   └── kotlin
│   │   │       └── dev
│   │   └── test
│   │       └── kotlin
│   │           └── dev
│   ├── README.md
│   └── build.gradle.kts
├── AGENTS.md
├── CHANGELOG.md
├── CODE_OF_CONDUCT.md
├── CONTRIBUTING.md
├── LICENSE
├── README.md
├── SECURITY.md
├── build.gradle.kts
├── cliff.toml
├── codecov.yml
├── gradle.properties
├── gradlew
├── gradlew.bat
├── local.properties.example
├── mkdocs.yml
├── release-please-config.json
├── requirements-docs.txt
├── settings.gradle.kts
└── version.txt

242 directories, 148 files
```
