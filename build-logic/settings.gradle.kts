@file:Suppress("UnstableApiUsage")

pluginManagement {
    repositories {
        // Maven Central first: Plugin Portal republishes a different detekt plugin-marker POM.
        // Exclude detekt from the Portal so resolution never picks the thin republish.
        mavenCentral()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        gradlePluginPortal {
            content {
                excludeGroup("dev.detekt")
                excludeGroupByRegex("io\\.gitlab\\.arturbosch\\.detekt.*")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        google()
        gradlePluginPortal {
            content {
                excludeGroup("dev.detekt")
                excludeGroupByRegex("io\\.gitlab\\.arturbosch\\.detekt.*")
            }
        }
    }
    versionCatalogs {
        create("libs") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "build-logic"
include("convention")
