package io.github.jdbenitez94.criollo.kmp.foundation.buildlogic

import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.io.File

/**
 * Defense against Google AndroidX metadata stub klibs duplicating JetBrains KMP artifacts.
 *
 * See https://youtrack.jetbrains.com/issue/KT-76034 — remove when upstream resolves metadata collisions.
 */
object AndroidxMetadataStubKlibs {
    val forbiddenKlibPrefixes = listOf(
        "androidx.lifecycle-",
        "androidx.compose.runtime-",
        "androidx.savedstate-",
    )

    /**
     * Written after [stripAllDirectories] so transform tasks know stubs must be regenerated
     * before the next `compile*KotlinMetadata` (strip mutates transform outputs in place).
     */
    const val STUBS_STRIPPED_MARKER = ".androidx-stubs-stripped"

    private val lifecycleAndSavedStatePrefixes = listOf(
        "androidx.lifecycle-",
        "androidx.savedstate-",
    )

    fun prefixes(includeComposeRuntime: Boolean): List<String> =
        if (includeComposeRuntime) forbiddenKlibPrefixes else lifecycleAndSavedStatePrefixes

    fun stripAllDirectories(directories: Iterable<File>, includeComposeRuntime: Boolean = true) {
        val klibPrefixes = prefixes(includeComposeRuntime)
        directories.forEach { stripDirectory(it, klibPrefixes) }
    }

    fun stubsStrippedMarker(transformedDir: File): File = File(transformedDir, STUBS_STRIPPED_MARKER)

    fun markStubsStripped(transformedDir: File) {
        if (!transformedDir.exists()) return
        stubsStrippedMarker(transformedDir).writeText("stripped\n")
    }

    fun clearStubsStrippedMarker(transformedDir: File) {
        stubsStrippedMarker(transformedDir).delete()
    }

    fun areStubsMarkedStripped(transformedDir: File): Boolean = stubsStrippedMarker(transformedDir).isFile

    fun stripDirectory(transformedDir: File, prefixes: List<String> = forbiddenKlibPrefixes) {
        if (!transformedDir.exists()) return
        transformedDir.listFiles()?.forEach { sourceSetDir ->
            if (!sourceSetDir.isDirectory) return@forEach
            sourceSetDir.listFiles()
                ?.filter { it.isFile && it.extension == "klib" }
                ?.filter { file -> prefixes.any { prefix -> file.name.startsWith(prefix) } }
                ?.forEach { it.delete() }
            val manifest = File(sourceSetDir, "${sourceSetDir.name}.json")
            if (manifest.exists()) {
                pruneManifest(manifest, prefixes)
            }
        }
        markStubsStripped(transformedDir)
    }

    private fun pruneManifest(manifest: File, prefixes: List<String>) {
        val entries = parseManifestEntries(manifest.readText())
        val kept = entries.filter { entry -> !shouldDropEntry(entry, prefixes) }
        manifest.writeText(formatManifestEntries(kept))
    }

    private fun shouldDropEntry(entry: Map<*, *>, prefixes: List<String>): Boolean {
        val filePath = entry["file"]?.toString() ?: return false
        val fileName = filePath.substringAfterLast('/').substringBefore('"').trim()
        return prefixes.any { prefix -> fileName.startsWith(prefix) }
    }

    internal fun parseManifestEntries(content: String): List<Map<*, *>> {
        val trimmed = content.trim()
        if (trimmed.isEmpty() || trimmed == "[]") return emptyList()
        val parsed = JsonSlurper().parseText(trimmed) as? List<*> ?: return emptyList()
        return parsed.filterIsInstance<Map<*, *>>()
    }

    internal fun formatManifestEntries(entries: List<Map<*, *>>): String {
        if (entries.isEmpty()) return "[]\n"
        return JsonOutput.toJson(entries) + "\n"
    }
}
