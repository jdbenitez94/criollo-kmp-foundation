package dev.jdbenitez94.criollo.kryptostore.crypto

import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * Atomic replace helper for sealed key/keyset files.
 *
 * [forceNonAtomicMove] is a test seam: when true, the ATOMIC_MOVE attempt is skipped so the
 * REPLACE_EXISTING fallback is exercised on filesystems that normally support atomic moves.
 */
internal object AtomicFileIo {
    @Volatile
    internal var forceNonAtomicMove: Boolean = false

    fun moveReplace(tmp: File, target: File) {
        try {
            if (forceNonAtomicMove) {
                throw AtomicMoveNotSupportedException(tmp.path, target.path, "forced non-atomic move")
            }
            Files.move(
                tmp.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(tmp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            tmp.delete()
        }
    }
}
