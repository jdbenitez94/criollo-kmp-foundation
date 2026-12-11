import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.process.ExecOperations
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import javax.inject.Inject

/**
 * Synchronizes the `.vault/` mirror Obsidian vault (directory and file symlinks preserving
 * exact repository relative paths without exposing `build/`, `node_modules/`, or `src/`)
 * and generates `.vault/.obsidian/snippets/hide-non-doc-folders.css`.
 */
@UntrackedTask(
    because = "Scans repository markdown and canvas files via git ls-files to sync .vault/ symlinks and CSS.",
)
abstract class SyncObsidianDocsFilterTask @Inject constructor(private val execOperations: ExecOperations) :
    DefaultTask() {
    @get:Internal
    abstract val rootDirProperty: DirectoryProperty

    @get:Internal
    abstract val outputCssFile: RegularFileProperty

    /** Executes the `.vault/` symlink mirror and Obsidian CSS allowlist synchronization. */
    @TaskAction
    fun sync() {
        val rootDir = rootDirProperty.get().asFile
        val docFiles = queryVaultFiles(rootDir)
        syncVaultMirrorSymlinks(rootDir, docFiles)
        val docDirs = collectVaultDocDirectories(docFiles)
        val cssContent = buildAllowlistCss(docDirs)

        val targetFile = outputCssFile.get().asFile
        targetFile.parentFile.mkdirs()
        val existing = if (targetFile.exists()) targetFile.readText(Charsets.UTF_8) else null
        if (existing != cssContent) {
            targetFile.writeText(cssContent, Charsets.UTF_8)
            logger.lifecycle("Updated ${targetFile.relativeTo(rootDir).path}")
        } else {
            logger.lifecycle("Obsidian docs filter is up-to-date.")
        }
    }

    private fun syncVaultMirrorSymlinks(rootDir: File, vaultFiles: List<String>) {
        val vaultDir = File(rootDir, ".vault")
        vaultDir.mkdirs()
        // Include build-logic so vault-relative links from config/*/README.md resolve
        // when the IDE opens files via `.vault/config/...` instead of `config/...`.
        val mirroredDirRoots = listOf("docs", "assets", "config", "build-logic")
        val expectedPaths = mutableSetOf<java.nio.file.Path>()
        for (dirRel in mirroredDirRoots) {
            if (!File(rootDir, dirRel).exists()) continue
            expectedPaths.add(vaultDir.toPath().resolve(dirRel).normalize())
            ensureRelativeSymlink(vaultDir = vaultDir, repoRelPath = dirRel)
        }
        for (fileRel in vaultFiles) {
            val coveredByDir = mirroredDirRoots.any { fileRel == it || fileRel.startsWith("$it/") }
            if (!coveredByDir) {
                expectedPaths.add(vaultDir.toPath().resolve(fileRel).normalize())
                ensureRelativeSymlink(vaultDir = vaultDir, repoRelPath = fileRel)
            }
        }
        pruneStaleVaultEntries(vaultDir.toPath(), expectedPaths)
    }

    private fun pruneStaleVaultEntries(vaultRoot: java.nio.file.Path, expectedSymlinks: Set<java.nio.file.Path>) {
        val obsidianDir = vaultRoot.resolve(".obsidian").normalize()
        Files.walk(vaultRoot).use { stream ->
            val paths = stream
                .sorted(Comparator.reverseOrder())
                .toList()
            for (path in paths) {
                val normalized = path.normalize()
                if (normalized == vaultRoot.normalize() ||
                    normalized == obsidianDir ||
                    normalized.startsWith(obsidianDir)
                ) {
                    continue
                }
                if (Files.isSymbolicLink(normalized)) {
                    if (normalized !in expectedSymlinks || !Files.exists(normalized)) {
                        Files.deleteIfExists(normalized)
                    }
                } else if (Files.isDirectory(normalized)) {
                    val isEmpty = Files.list(normalized).use { it.findAny().isEmpty }
                    if (isEmpty) {
                        Files.deleteIfExists(normalized)
                    }
                }
            }
        }
    }

    private fun ensureRelativeSymlink(vaultDir: File, repoRelPath: String) {
        val linkPath = vaultDir.toPath().resolve(repoRelPath)
        val depth = repoRelPath.count { it == '/' } + 1
        val prefix = List(depth) { ".." }.joinToString("/")
        val targetRel = Paths.get("$prefix/$repoRelPath")
        Files.createDirectories(linkPath.parent)
        if (Files.isSymbolicLink(linkPath)) {
            if (Files.readSymbolicLink(linkPath) == targetRel) return
            Files.delete(linkPath)
        } else if (Files.exists(linkPath)) {
            return
        }
        Files.createSymbolicLink(linkPath, targetRel)
    }

    private fun queryVaultFiles(rootDir: File): List<String> {
        val stdout = ByteArrayOutputStream()
        execOperations.exec {
            workingDir = rootDir
            commandLine("git", "ls-files", "--cached", "--others", "--exclude-standard", "*.md", "*.canvas")
            standardOutput = stdout
        }
        return stdout
            .toString(Charsets.UTF_8)
            .lineSequence()
            .map { it.trim().replace('\\', '/') }
            .filter {
                it.isNotEmpty() &&
                    !it.startsWith(".") &&
                    !it.startsWith("site/")
            }
            .toList()
    }

    private fun collectVaultDocDirectories(vaultFiles: List<String>): Set<String> {
        val dirs = sortedSetOf<String>()
        for (path in vaultFiles) {
            val parts = path.split('/')
            val dirParts = parts.dropLast(1)
            if (parts.size >= 2 && dirParts.none { it.startsWith(".") }) {
                for (depth in 1..dirParts.size) {
                    dirs.add(dirParts.take(depth).joinToString("/"))
                }
            }
        }
        return dirs
    }

    private fun buildAllowlistCss(docDirs: Set<String>): String {
        val rootDocFolders =
            docDirs
                .map { it.substringBefore('/') }
                .toSortedSet()

        val sb = StringBuilder()
        sb.appendLine("/* Auto-generated by ./gradlew syncObsidianDocsFilter — do not edit manually. */")
        sb.appendLine("/* 1. Hide all root-level folders in docs/ vault except documentation roots */")
        sb.append(".nav-folder:has(> .nav-folder-title:not([data-path*=\"/\"])")
        for (root in rootDocFolders) {
            sb.append(":not([data-path=\"$root\"])")
        }
        sb.appendLine(") {")
        sb.appendLine("  display: none;")
        sb.appendLine("}")

        val rootsWithoutSubdirs = mutableListOf<String>()
        val rootsWithSubdirs = sortedMapOf<String, List<String>>()

        for (root in rootDocFolders) {
            val subdirs = docDirs.filter { it.startsWith("$root/") }.sorted()
            if (subdirs.isEmpty()) {
                rootsWithoutSubdirs.add(root)
            } else {
                rootsWithSubdirs[root] = subdirs
            }
        }

        if (rootsWithoutSubdirs.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("/* 2. Hide all subfolders inside vault roots that only have top-level docs */")
            rootsWithoutSubdirs.forEachIndexed { idx, root ->
                val suffix = if (idx < rootsWithoutSubdirs.lastIndex) "," else " {"
                sb.appendLine(".nav-folder:has(> .nav-folder-title[data-path^=\"$root/\"])$suffix")
            }
            sb.appendLine("  display: none;")
            sb.appendLine("}")
        }

        if (rootsWithSubdirs.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("/* 3. Allow only specific documentation subfolders inside multi-level roots */")
            for ((root, subdirs) in rootsWithSubdirs) {
                sb.append(".nav-folder:has(> .nav-folder-title[data-path^=\"$root/\"]")
                for (sub in subdirs) {
                    sb.append(":not([data-path=\"$sub\"])")
                }
                sb.appendLine(") {")
                sb.appendLine("  display: none;")
                sb.appendLine("}")
            }
        }

        sb.appendLine()
        sb.appendLine("/* 4. Hide non-markdown files inside symlinked assets/ and config/ */")
        sb.appendLine(""".nav-file:has(> .nav-file-title[data-path^="assets/"]:not([data-path$=".md"])),""")
        sb.appendLine(""".nav-file:has(> .nav-file-title[data-path^="config/"]:not([data-path$=".md"])) {""")
        sb.appendLine("  display: none;")
        sb.appendLine("}")

        return sb.toString()
    }
}
