@file:Suppress("UnstableApiUsage")

pluginManagement {
    resolutionStrategy {
        eachPlugin {
            // Bypass plugin-marker POM (Central vs Portal republish + CI 429 → "not found").
            if (requested.id.id == "dev.detekt") {
                useModule("dev.detekt:detekt-gradle-plugin:${requested.version}")
            }
        }
    }
    repositories {
        // Prefer a CI-prefetched ~/.m2 copy when present.
        mavenLocal()
        // Keep detekt off repo.maven.apache.org (GH Actions 429s disable MavenRepo).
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
        // Mirror before Central/Portal for Kotlin and other Maven artifacts. Plugin Portal
        // proxies Central; a 429 there disables the whole Portal repo and breaks kotlin-dsl.
        maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        mavenCentral()
        google()
        gradlePluginPortal {
            content {
                // Plugin markers / Gradle plugin artifacts only — never proxy Central.
                includeGroupByRegex("org\\.gradle(\\..*)?")
                includeGroupByRegex("org\\.jlleitschuh\\.gradle(\\..*)?")
                includeGroup("com.gradle")
                includeGroup("com.gradle.plugin-publish")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Mirror first so Kotlin/stdlib never hit Portal→Central (429 disables Portal).
        // Portal stays last and unfiltered for compile deps (CycloneDX, OWASP, …).
        mavenLocal()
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
