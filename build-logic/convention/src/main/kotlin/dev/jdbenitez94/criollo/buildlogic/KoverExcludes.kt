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
            // Real Security.framework load + JNA mapper; exercised on macos-15 Keychain CI.
            // Linux Quality covers read/write/checkStatus via JvmCryptoTestSeams overrides.
            "dev.jdbenitez94.criollo.kryptostore.crypto.MacOsKeychainMasterKeyStore*",
            "dev.jdbenitez94.criollo.kryptostore.crypto.SecurityFunctionMapper*",
            // Non-web quarantine actuals are intentional no-ops (JS owns localStorage quarantine).
            "dev.jdbenitez94.criollo.kryptostore.serializers.WebStoreQuarantine_jvmKt*",
            "dev.jdbenitez94.criollo.kryptostore.serializers.WebStoreQuarantine_androidKt*",
            "dev.jdbenitez94.criollo.kryptostore.serializers.WebStoreQuarantine_iosKt*",
            "dev.jdbenitez94.criollo.ui.PlatformSystemBarStyle_androidKt*",
            "dev.jdbenitez94.criollo.ui.PlatformAutofill_androidKt*",
            "dev.jdbenitez94.criollo.ui.KeyboardOptionsExt_androidKt*",
            "dev.jdbenitez94.criollo.ui.ThemeMode_androidKt*",
            "dev.jdbenitez94.criollo.ui.BootstrapWebDarkTheme_androidKt*",
            "dev.jdbenitez94.criollo.ui.WebSplash_androidKt*",
        )
        annotatedBy(
            // Criollo coverage toolkit (Kover 0.9: declaration-level exclude for both counters)
            "dev.jdbenitez94.criollo.annotations.CoverageExclude",
            "dev.jdbenitez94.criollo.annotations.CoverageExclude\$Lines",
            "dev.jdbenitez94.criollo.annotations.CoverageExclude\$Branches",
            // Transition compatibility for consumers still importing criollo.testing.CoverageExclude
            "dev.jdbenitez94.criollo.testing.CoverageExclude",
            "dev.jdbenitez94.criollo.testing.CoverageExclude\$Lines",
            "dev.jdbenitez94.criollo.testing.CoverageExclude\$Branches",
        )
    }
}
