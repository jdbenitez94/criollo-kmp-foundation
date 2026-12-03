# Consuming Criollo from Consumer before Central publish

Consumer already depends on `dev.jdbenitez94.criollo:*` SNAPSHOTs and resolves `mavenLocal()`.
To dogfood `@CoverageExclude` / other unpublished Criollo APIs **before** Maven Central:

## Option A — `publishToMavenLocal` (preferred for CI-like resolution)

```bash
# In criollo-kmp-foundation (this PR / branch)
./gradlew publishToMavenLocal -Psigning.required=false

# In consumer
# Ensure mavenLocal() is first in dependencyResolutionManagement (already present).
# Bump criollo-kmp-foundation version.ref if needed to match criolloResolvedVersion().
./gradlew :ktx:compileKotlinJvm   # or the module that migrates CoverageExclude
```

Published coords include `:annotations` (`dev.jdbenitez94.criollo:annotations`) which ships
`dev.jdbenitez94.criollo.annotations.CoverageExclude(why)` (multiplatform, no JUnit dependency).

## Option B — composite `includeBuild`

In Consumer `settings.gradle.kts` (local only; do not commit machine paths without a property):

```kotlin
val criolloPath = providers.gradleProperty("criollo.composite.path")
    .orElse(providers.environmentVariable("CRIOLLO_COMPOSITE_PATH"))
    .orNull
if (criolloPath != null) {
    includeBuild(criolloPath) {
        dependencySubstitution {
            substitute(module("dev.jdbenitez94.criollo:annotations")).using(project(":annotations"))
            // add other modules as needed
        }
    }
}
```

Run Consumer with `-Pcriollo.composite.path=/absolute/path/to/criollo-kmp-foundation`.

## Migration note

Consumer’s `dev.jdbenitez94.consumer.core.annotations.CoverageExclude` has **no** `why`
parameter. Criollo’s annotation **requires** `why`. KMP modules should depend on `:annotations`
(not `:testing`), migrate call sites to `@CoverageExclude(why = "…")`, and wire Kover
`annotatedBy` to `dev.jdbenitez94.criollo.annotations.CoverageExclude` (+ `$Lines` / `$Branches`).
