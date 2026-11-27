# Kover coverage

Coverage is configured via Gradle convention plugins (Kover 0.9.x DSL), not a checked-in `kover.xml`.

## Plugins

| Plugin ID | Applied to | Role |
| --- | --- | --- |
| `convention.kover.library` | Published KMP/JVM libraries | Per-module reports + `minBound(100)` |
| `convention.kover.aggregation` | Root (via `convention.root`) | Merges all 12 library modules and enforces `minBound(100)` |

Implementation: [`KoverLibraryConventionPlugin.kt`](../../build-logic/convention/src/main/kotlin/KoverLibraryConventionPlugin.kt), [`KoverAggregationConventionPlugin.kt`](../../build-logic/convention/src/main/kotlin/KoverAggregationConventionPlugin.kt), [`CriolloKoverPolicy.kt`](../../build-logic/convention/src/main/kotlin/io/github/jdbenitez94/criollo/kmp/foundation/buildlogic/CriolloKoverPolicy.kt).

## Thresholds

- **All published libraries (12 modules):** `:coroutines`, `:coroutines:compose`, `:coroutines:viewmodel`, `:result`, `:runtime`, `:kryptostore`, `:kryptostore:crypto`, `:kryptostore:serializers`, `:kryptostore:preferences`, `:kryptostore:android`, `:kryptostore:migrate-android`, `:testing` — minimum **100%** line coverage (`published-library-line-coverage`).
- `:bom` and `:project-conventions` are outside the merged Kover gate (platform BOM / Gradle plugin).
- **Exclusions (`KoverExcludes.kt`):** empty module markers (`KryptostoreAndroidMarker`, `KryptostoreMigrateMarker`, `KryptostoreMigrateAndroid`) and Android-framework-only `KeyStore` wrappers (`PlatformCrypto_androidKt*`, `AndroidKeystoreMasterAeadFactory*`).

## Commands

```bash
./gradlew koverVerify          # fail if below 100% threshold
./gradlew koverXmlReport       # XML report for Codecov/Codacy
./gradlew koverHtmlReport      # HTML report
./gradlew qualityCheck         # includes koverVerify
```
