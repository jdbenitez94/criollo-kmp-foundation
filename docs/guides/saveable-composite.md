# Consuming Criollo from Saveable before Central publish

Saveable already depends on `dev.jdbenitez94.criollo:*` SNAPSHOTs and resolves `mavenLocal()`.
To dogfood `@CoverageExclude` / other unpublished Criollo APIs **before** Maven Central:

## Option A — `publishToMavenLocal` (preferred for CI-like resolution)

```bash
# In criollo-kmp-foundation (this PR / branch)
./gradlew publishToMavenLocal -Psigning.required=false

# In saveable
# Ensure mavenLocal() is first in dependencyResolutionManagement (already present).
# Bump criollo-kmp-foundation version.ref if needed to match criolloResolvedVersion().
./gradlew :ktx:compileKotlinJvm   # or the module that migrates CoverageExclude
```

Published coords include `:testing` (`dev.jdbenitez94.criollo:testing`) which ships
`dev.jdbenitez94.criollo.testing.CoverageExclude(why)`.

## Option B — composite `includeBuild`

In Saveable `settings.gradle.kts` (local only; do not commit machine paths without a property):

```kotlin
val criolloPath = providers.gradleProperty("criollo.composite.path")
    .orElse(providers.environmentVariable("CRIOLLO_COMPOSITE_PATH"))
    .orNull
if (criolloPath != null) {
    includeBuild(criolloPath) {
        dependencySubstitution {
            substitute(module("dev.jdbenitez94.criollo:testing")).using(project(":testing"))
            // add other modules as needed
        }
    }
}
```

Run Saveable with `-Pcriollo.composite.path=/absolute/path/to/criollo-kmp-foundation`.

## Migration note

Saveable’s `dev.jdbenitez94.saveable.core.annotations.CoverageExclude` has **no** `why`
parameter. Criollo’s annotation **requires** `why`. Prefer migrating call sites to
`@CoverageExclude(why = "…")` and wiring Kover `annotatedBy` to the Criollo FQN.
