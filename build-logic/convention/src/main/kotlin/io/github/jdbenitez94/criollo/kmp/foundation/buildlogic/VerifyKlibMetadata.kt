package io.github.jdbenitez94.criollo.kmp.foundation.buildlogic

import java.io.File

object VerifyKlibMetadata {
    val sentinelModulePaths = listOf(
        ":coroutines:compose",
        ":coroutines:viewmodel",
        ":kryptostore:android",
        ":kryptostore:migrate-android",
    )

    fun findForbiddenAndroidxStubs(modulePath: String, transformedDir: File): List<String> {
        if (!transformedDir.exists()) return emptyList()
        return transformedDir.walkTopDown()
            .filter { it.isFile && it.extension == "klib" }
            .map { it.name }
            .filter { name -> AndroidxMetadataStubKlibs.forbiddenKlibPrefixes.any(name::startsWith) }
            .map { name -> "$modulePath:$name" }
            .toList()
    }

    fun verifySentinelDirs(sentinelDirs: Map<String, File>) {
        val violations = sentinelDirs.flatMap { (modulePath, transformedDir) ->
            findForbiddenAndroidxStubs(modulePath, transformedDir)
        }
        check(violations.isEmpty()) {
            buildString {
                appendLine("AndroidX metadata stub klibs must not appear in kotlinTransformedMetadataLibraries.")
                appendLine("Run ./gradlew cleanKotlinTransformedMetadata and rebuild, or fix RootPlugin exclusions.")
                violations.forEach { violation -> appendLine("  - $violation") }
            }
        }
    }

    fun cleanTransformedMetadataDirs(transformedDirs: Iterable<File>) {
        transformedDirs.forEach { transformedDir ->
            if (transformedDir.exists()) {
                transformedDir.deleteRecursively()
            }
        }
    }
}
