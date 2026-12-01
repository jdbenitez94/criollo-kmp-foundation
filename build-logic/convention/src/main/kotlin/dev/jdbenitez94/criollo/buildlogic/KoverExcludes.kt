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
            "dev.jdbenitez94.criollo.ui.PlatformSystemBarStyle_androidKt*",
            "dev.jdbenitez94.criollo.ui.PlatformAutofill_androidKt*",
            "dev.jdbenitez94.criollo.ui.KeyboardOptionsExt_androidKt*",
            "dev.jdbenitez94.criollo.ui.ThemeMode_androidKt*",
            "dev.jdbenitez94.criollo.ui.BootstrapWebDarkTheme_androidKt*",
            "dev.jdbenitez94.criollo.ui.WebSplash_androidKt*",
        )
        annotatedBy(
            "kotlin.Deprecated",
        )
    }
}
