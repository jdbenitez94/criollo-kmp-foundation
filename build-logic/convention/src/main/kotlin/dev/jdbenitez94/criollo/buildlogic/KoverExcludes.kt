package dev.jdbenitez94.criollo.buildlogic

import kotlinx.kover.gradle.plugin.dsl.KoverReportFilter

internal object KoverExcludes {
    fun KoverReportFilter.applyLibraryExcludes() {
        classes(
            "*_Generated*",
            $$"*$Companion",
            // Empty KMP module markers & Android-framework-only KeyStore wrapper
            "dev.jdbenitez94.criollo.kryptostore.android.KryptostoreAndroidMarker",
            "dev.jdbenitez94.criollo.kryptostore.migrate.KryptostoreMigrateMarker",
            "dev.jdbenitez94.criollo.kryptostore.migrate.KryptostoreMigrateAndroid",
            "dev.jdbenitez94.criollo.kryptostore.crypto.PlatformCrypto_androidKt*",
            "dev.jdbenitez94.criollo.kryptostore.crypto.AndroidKeystoreMasterAeadFactory*",
        )
        annotatedBy(
            "kotlin.Deprecated",
        )
    }
}
