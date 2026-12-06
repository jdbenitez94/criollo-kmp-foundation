# Detekt configuration

Static analysis is configured via [`DetektConventionPlugin`](../../build-logic/convention/src/main/kotlin/DetektConventionPlugin.kt),
supporting both Detekt 2.x (active in Gradle) and Detekt 1.x (IDE plugins).

## Plugins & wiring

| Mode                    | Plugin ID                     | Config file                      |
|-------------------------|-------------------------------|----------------------------------|
| Detekt 2.x (default)    | `dev.detekt`                  | [`detekt-v2.yml`](detekt-v2.yml) |
| Detekt 1.x (IDE parity) | `io.gitlab.arturbosch.detekt` | [`detekt.yml`](detekt.yml)       |

- **Included build `:build-logic`:** Runs Detekt via `./gradlew :build-logic:convention:detekt` (wired into `qualityCheck`).
- **Source filtering:** `DetektConventionPlugin` restricts `source` to handwritten Kotlin source sets
  (`commonMain`, `commonTest`, `androidMain`, `androidHostTest`, `iosMain`, `jvmMain`, `jsMain`, `wasmJsMain`, `webMain`, `nonWebMain`, etc.),
  keeping `build/` and `generated/` out of Detekt.

## Configuration files

| File                             | Purpose                                                                                                                                   |
|----------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------|
| [`detekt-v2.yml`](detekt-v2.yml) | Active monorepo Detekt 2.x ruleset (`ComplexCondition`, `LargeClass`, `MatchingDeclarationName` excluding `*.*.kt`, `ReturnCount.max: 5`) |
| [`detekt.yml`](detekt.yml)       | Synchronized Detekt 1.x ruleset for IDE plugins (`formatting: active: false` for KtLint parity, `LargeClass`, `MatchingDeclarationName`)  |
| [`baseline.xml`](baseline.xml)   | Shared empty baseline file (regenerated via `./gradlew detektProjectBaseline`)                                                            |

## Commands

```bash
./gradlew detekt                         # run Detekt 2.x across all subprojects
./gradlew :build-logic:convention:detekt # run Detekt on :build-logic included build
./gradlew detektProjectBaseline          # regenerate config/detekt/baseline.xml
./gradlew qualityCheck                   # includes detekt + :build-logic:convention:detekt
```
