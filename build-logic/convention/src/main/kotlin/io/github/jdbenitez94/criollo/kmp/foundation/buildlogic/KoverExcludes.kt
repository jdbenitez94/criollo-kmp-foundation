package io.github.jdbenitez94.criollo.kmp.foundation.buildlogic

import kotlinx.kover.gradle.plugin.dsl.KoverReportFilter

internal object KoverExcludes {
    fun KoverReportFilter.applyLibraryExcludes() {
        classes(
            "*_Generated*",
            $$"*$Companion",
            // Empty KMP module markers & Android-framework-only KeyStore wrapper
            "io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.android.KryptostoreAndroidMarker",
            "io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.migrate.KryptostoreMigrateMarker",
            "io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.migrate.KryptostoreMigrateAndroid",
            "io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.crypto.PlatformCrypto_androidKt*",
            "io.github.jdbenitez94.criollo.kmp.foundation.kryptostore.crypto.AndroidKeystoreMasterAeadFactory*",
        )
        annotatedBy(
            "kotlin.Deprecated",
        )
    }
}
