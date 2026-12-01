# Kover coverage

Coverage is configured via Gradle convention plugins (Kover 0.9.x DSL), not a checked-in `kover.xml`.

## Plugins

| Plugin ID | Applied to | Role |
| --- | --- | --- |
| `convention.kover.library` | Published KMP/JVM libraries | Per-module reports + 100% LINE and BRANCH |
| `convention.kover.aggregation` | Root (via `convention.root`) | Merges all published library modules and enforces 100% LINE and BRANCH |

Implementation: [`KoverLibraryConventionPlugin.kt`](../../build-logic/convention/src/main/kotlin/KoverLibraryConventionPlugin.kt),
[`KoverAggregationConventionPlugin.kt`](../../build-logic/convention/src/main/kotlin/KoverAggregationConventionPlugin.kt),
[`CriolloKoverPolicy.kt`](../../build-logic/convention/src/main/kotlin/dev/jdbenitez94/criollo/buildlogic/CriolloKoverPolicy.kt).

## Thresholds

- **All published libraries (13 modules):** `:coroutines`, `:coroutines:compose`, `:coroutines:viewmodel`,
  `:result`, `:runtime`, `:kryptostore`, `:kryptostore:crypto`, `:kryptostore:serializers`,
  `:kryptostore:preferences`, `:kryptostore:android`, `:kryptostore:migrate-android`, `:ui`, `:testing`
  — minimum **100%** line coverage (`*-line-coverage`) and **100%** branch coverage (`*-branch-coverage`).
- `:bom` and `:project-conventions` are outside the merged Kover gate (platform BOM / Gradle plugin).
- **Exclusions (`KoverExcludes.kt`):** empty module markers (`KryptostoreAndroidMarker`, `KryptostoreMigrateMarker`,
  `KryptostoreMigrateAndroid`) and Android-framework-only `KeyStore` wrappers (`PlatformCrypto_androidKt*`, `AndroidKeystoreMasterAeadFactory*`).

## Commands

```bash
./gradlew koverVerify          # fail if below 100% LINE or BRANCH
./gradlew koverXmlReport       # XML report for Codecov/Codacy
./gradlew koverHtmlReport      # HTML report
./gradlew qualityCheck         # includes koverVerify
```
