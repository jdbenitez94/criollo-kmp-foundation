@file:Suppress("UnstableApiUsage")

pluginManagement {
    resolutionStrategy {
        eachPlugin {
            // Bypass plugin-marker POM (Central vs Portal republish + CI 429→"not found").
            if (requested.id.id == "dev.detekt") {
                useModule("dev.detekt:detekt-gradle-plugin:${requested.version}")
            }
        }
    }
    repositories {
        // Prefer a CI-prefetched ~/.m2 copy when present (see scripts/ci-prefetch-detekt.sh).
        mavenLocal()
        // Keep detekt off repo.maven.apache.org: GH Actions 429s disable MavenRepo and
        // still report "plugin was not found" even when the googleapis mirror is listed.
        exclusiveContent {
            forRepository {
                maven {
                    name = "MavenCentralGoogleMirror"
                    url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
                }
            }
            filter {
                includeGroup("dev.detekt")
                includeGroupByRegex("io\\.gitlab\\.arturbosch\\.detekt.*")
                includeGroupByRegex("io\\.github\\.detekt(\\..*)?")
            }
        }
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        google()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenLocal()
        exclusiveContent {
            forRepository {
                maven {
                    name = "MavenCentralGoogleMirror"
                    url = uri("https://maven-central.storage-download.googleapis.com/maven2/")
                }
            }
            filter {
                includeGroup("dev.detekt")
                includeGroupByRegex("io\\.gitlab\\.arturbosch\\.detekt.*")
                includeGroupByRegex("io\\.github\\.detekt(\\..*)?")
            }
        }
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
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
