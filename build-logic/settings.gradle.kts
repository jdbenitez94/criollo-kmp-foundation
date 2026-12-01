@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        // Pin detekt plugin markers to Maven Central: Plugin Portal publishes a different
        // marker POM (same coordinates) that fails dependency verification intermittently.
        exclusiveContent {
            forRepository { mavenCentral() }
            filter {
                includeGroupByRegex("dev\\.detekt.*")
            }
        }
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        exclusiveContent {
            forRepository { mavenCentral() }
            filter {
                includeGroupByRegex("dev\\.detekt.*")
            }
        }
        // Maven Central before Plugin Portal so verified marker POMs win when
        // exclusiveContent does not apply.
        mavenCentral()
        google()
        gradlePluginPortal()
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include("convention")
