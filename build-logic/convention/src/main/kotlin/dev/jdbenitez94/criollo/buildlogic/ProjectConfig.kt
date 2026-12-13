@file:Suppress("ConstPropertyName")

package dev.jdbenitez94.criollo.buildlogic

object ProjectConfig {
    const val version = "0.4.3" // x-release-please-version
    const val group = "dev.jdbenitez94.criollo"

    /** Must match `group` in `build-logic/convention/build.gradle.kts`. */
    object BuildLogic {
        const val group = "dev.jdbenitez94.criollo.buildlogic"
    }

    object Artifacts {
        const val bom = "bom"
        const val annotations = "annotations"
        const val coroutines = "coroutines"
        const val coroutinesCompose = "coroutines-compose"
        const val coroutinesViewmodel = "coroutines-viewmodel"
        const val result = "result"
        const val runtime = "runtime"
        const val kryptostore = "kryptostore"
        const val kryptostoreCrypto = "kryptostore-crypto"
        const val kryptostoreSerializers = "kryptostore-serializers"
        const val kryptostorePreferences = "kryptostore-preferences"
        const val kryptostoreAndroid = "kryptostore-android-delegates"
        const val kryptostoreMigrateAndroid = "kryptostore-migrate-android"
        const val ui = "ui"
        const val testing = "testing"
        const val projectConventions = "project-conventions"
    }

    /** Published Gradle plugin id for consumer project style/config sync. */
    const val projectConventionsPluginId =
        "dev.jdbenitez94.criollo.project-conventions"

    /** Published Gradle plugin id for JUnit 5 `@Tag` filtering and dedicated test suite tasks. */
    const val testingConventionsPluginId =
        "dev.jdbenitez94.criollo.testing-conventions"

    object Publishing {
        const val repoUrl = "https://github.com/jdbenitez94/criollo-kmp-foundation"
        const val websiteUrl = "https://criollo-kmp-foundation.jdbenitez94.dev/"
        const val issuesUrl = "$repoUrl/issues"
        const val inceptionYear = "2026"
        const val licenseName = "The Apache License, Version 2.0"
        const val licenseUrl = "https://www.apache.org/licenses/LICENSE-2.0.txt"
        const val licenseDistribution = "repo"
        const val developerId = "jdbenitez94"
        const val developerName = "Joaquin Daniel Benitez"
        const val developerUrl = "https://github.com/jdbenitez94"

        // Central Publisher Portal (OSSRH staging compatibility API; s01 OSSRH is EOL).
        const val mavenCentralReleaseUrl =
            "https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2/"
        const val mavenCentralSnapshotUrl =
            "https://central.sonatype.com/repository/maven-snapshots/"

        /** Default GitHub Packages Maven URL (override with -Pcriollo.githubPackagesRepository=owner/repo). */
        const val githubPackagesRepository = "jdbenitez94/criollo-kmp-foundation"
    }

    object Android {
        const val compileSdk = 37
        const val compileSdkMinor = 2
        const val minSdk = 24
    }

    object Namespaces {
        const val coroutines = "$group.coroutines"
        const val coroutinesCompose = "$group.coroutines.compose"
        const val coroutinesViewmodel = "$group.coroutines.viewmodel"
        const val result = "$group.result"
        const val runtime = "$group.runtime"
        const val kryptostore = "$group.kryptostore"
        const val kryptostoreCrypto = "$group.kryptostore.crypto"
        const val kryptostoreSerializers = "$group.kryptostore.serializers"
        const val kryptostorePreferences = "$group.kryptostore.preferences"
        const val kryptostoreAndroid = "$group.kryptostore.android"
        const val kryptostoreMigrateAndroid = "$group.kryptostore.migrate"
        const val ui = "$group.ui"
        const val annotations = "$group.annotations"
    }
}
