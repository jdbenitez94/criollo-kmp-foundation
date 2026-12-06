package dev.jdbenitez94.criollo.buildlogic

/** Published Maven library modules included in root Kover merge + 100% line coverage gate. */
val CRIOLLO_KOVER_PUBLISHED_LIBRARY_MODULES = listOf(
    ":annotations",
    ":coroutines",
    ":coroutines:compose",
    ":coroutines:viewmodel",
    ":result",
    ":runtime",
    ":kryptostore",
    ":kryptostore:crypto",
    ":kryptostore:serializers",
    ":kryptostore:preferences",
    ":kryptostore:android",
    ":kryptostore:migrate-android",
    ":ui",
    ":testing",
)

/** Modules that participate in the merged Kover report. */
val CRIOLLO_KOVER_MERGED_MODULE_PATHS: Set<String> =
    CRIOLLO_KOVER_PUBLISHED_LIBRARY_MODULES.toSet()
