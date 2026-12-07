package dev.jdbenitez94.criollo.kryptostore.crypto

import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import java.security.SecureRandom
import java.util.EnumSet

/**
 * Reduced-security fallback for Windows/Linux: master key bytes in a owner-only file under
 * `~/.kryptostore/<appId>/`. Prefer OS credential stores when available.
 *
 * Unexpected key-file lengths fail closed (no silent regenerate) so a truncated write cannot
 * mint a new wrapping key and orphan existing keysets.
 */
internal class PosixSealedFileMasterKeyStore(private val appId: String) : JvmSecureMasterKeyStore {
    override fun readOrCreate(account: String): ByteArray {
        val baseDir = File(System.getProperty("user.home"), ".kryptostore/$appId/crypto").apply {
            mkdirs()
            val _ = runCatching {
                Files.setPosixFilePermissions(
                    toPath(),
                    EnumSet.of(
                        PosixFilePermission.OWNER_READ,
                        PosixFilePermission.OWNER_WRITE,
                        PosixFilePermission.OWNER_EXECUTE,
                    ),
                )
            }
        }
        val keyFile = File(baseDir, "$account.key")
        if (keyFile.exists()) {
            val existing = keyFile.readBytes()
            require(existing.size == MASTER_KEY_BYTES) {
                "posix master key at ${keyFile.path} must be $MASTER_KEY_BYTES bytes, got ${existing.size}"
            }
            return existing
        }
        val generated = ByteArray(MASTER_KEY_BYTES).also { SecureRandom().nextBytes(it) }
        writeAtomically(keyFile, generated)
        val _ = runCatching {
            Files.setPosixFilePermissions(
                keyFile.toPath(),
                EnumSet.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                ),
            )
        }
        return generated
    }

    private fun writeAtomically(file: File, bytes: ByteArray) {
        val tmp = File(file.parentFile, "${file.name}.tmp")
        tmp.writeBytes(bytes)
        AtomicFileIo.moveReplace(tmp, file)
    }

    private companion object {
        const val MASTER_KEY_BYTES = 32
    }
}
