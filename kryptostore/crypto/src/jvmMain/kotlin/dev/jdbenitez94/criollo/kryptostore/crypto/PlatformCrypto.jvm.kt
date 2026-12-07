package dev.jdbenitez94.criollo.kryptostore.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import java.util.EnumSet
import kotlin.time.Clock

internal fun createJvmTinkStack(
    appId: String,
    rotationConfig: KeyRotationConfig = KeyRotationConfig.DEFAULT,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): PlatformCryptoStack {
    AeadConfig.register()
    val baseDir = File(System.getProperty("user.home"), ".kryptostore/$appId").apply {
        mkdirs()
        sealPosixDirectory(this)
    }
    val masterAead = JvmMasterKeyAead(appId)
    val keysetName = "keyset"
    val keysetFile = File(baseDir, "$keysetName.enc")
    val rotationFile = File(baseDir, "rotation.properties")
    val associatedData = appId.toByteArray()

    val keysetHandle = loadOrCreateJvmKeyset(keysetFile, rotationFile, masterAead, associatedData)
    val aeadProvider = TinkAeadProvider(keysetHandle)
    val cipher = TinkCipher(aeadProvider, dispatcher)
    val keyRotator = JvmTimeBasedKeyRotator(
        keysetHandle = keysetHandle,
        aeadProvider = aeadProvider,
        keysetFile = keysetFile,
        rotationFile = rotationFile,
        masterAead = masterAead,
        associatedData = associatedData,
        config = rotationConfig,
    )

    return PlatformCryptoStack(
        cipher = cipher,
        keyRotator = keyRotator,
        postRotationInit = { aeadProvider.initialize() },
    )
}

private fun loadOrCreateJvmKeyset(
    keysetFile: File,
    rotationFile: File,
    masterAead: Aead,
    associatedData: ByteArray,
): KeysetHandle {
    if (keysetFile.exists() && keysetFile.length() > 0) {
        val serialized = keysetFile.readBytes()
        return serialized.parseEncryptedKeyset(masterAead, associatedData)
    }
    val newHandle = KeysetHandle.newBuilder()
        .addEntry(
            KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                .withRandomId()
                .makePrimary(),
        )
        .build()
    val encrypted = newHandle.serializeEncryptedKeyset(masterAead, associatedData)
    writeBytesAtomically(keysetFile, encrypted)
    // Stamp creation time so the first initialize() does not treat "never rotated" as overdue.
    val now = Clock.System.now().toEpochMilliseconds()
    writeJvmRotationStamp(rotationFile, lastRotationMs = now, reencryptPendingMs = 0L)
    return newHandle
}

private class JvmTimeBasedKeyRotator(
    private var keysetHandle: KeysetHandle,
    private val aeadProvider: TinkAeadProvider,
    private val keysetFile: File,
    private val rotationFile: File,
    private val masterAead: Aead,
    private val associatedData: ByteArray,
    private val config: KeyRotationConfig = KeyRotationConfig.DEFAULT,
) : KeyRotator {
    override suspend fun rotateKeyIfNeeded(): Boolean {
        val state = readJvmRotationState(rotationFile)
        if (state.reencryptPendingMs != 0L) {
            return true
        }
        val lastRotation = state.lastRotationMs
        val now = Clock.System.now().toEpochMilliseconds()
        val rotated = when {
            isWithinRotationPeriod(lastRotation, now, config.rotationPeriod.inWholeMilliseconds) -> false

            isUnsetRotationStamp(lastRotation) -> {
                // Existing install without a stamp: record now without rotating.
                writeJvmRotationStamp(rotationFile, lastRotationMs = now, reencryptPendingMs = 0L)
                false
            }

            else -> {
                val newHandle = keysetHandle.withRotatedAes256GcmPrimary()
                val encrypted = newHandle.serializeEncryptedKeyset(masterAead, associatedData)
                writeBytesAtomically(keysetFile, encrypted)
                writeJvmRotationStamp(rotationFile, lastRotationMs = 0L, reencryptPendingMs = now)
                keysetHandle = newHandle
                aeadProvider.replaceKeyset(newHandle)
                true
            }
        }
        return rotated
    }

    override suspend fun commitRotationStamp() {
        val state = readJvmRotationState(rotationFile)
        if (state.reencryptPendingMs == 0L) {
            return
        }
        writeJvmRotationStamp(rotationFile, lastRotationMs = state.reencryptPendingMs, reencryptPendingMs = 0L)
    }
}

private fun readJvmRotationState(rotationFile: File): JvmRotationState {
    if (!rotationFile.exists()) {
        return JvmRotationState(0L, 0L)
    }
    return parseJvmRotationFileText(rotationFile.readText())
}

private fun writeJvmRotationStamp(
    rotationFile: File,
    lastRotationMs: Long,
    reencryptPendingMs: Long,
) {
    writeTextAtomically(rotationFile, formatJvmRotationFileText(lastRotationMs, reencryptPendingMs))
}

public actual fun createPlatformCryptoStack(appId: String, rotationConfig: KeyRotationConfig): PlatformCryptoStack = createJvmTinkStack(appId, rotationConfig)

private val posixDirectoryPermissions = EnumSet.of(
    PosixFilePermission.OWNER_READ,
    PosixFilePermission.OWNER_WRITE,
    PosixFilePermission.OWNER_EXECUTE,
)

private val posixFilePermissions = EnumSet.of(
    PosixFilePermission.OWNER_READ,
    PosixFilePermission.OWNER_WRITE,
)

private fun sealPosixDirectory(directory: File) {
    val _ = runCatching {
        Files.setPosixFilePermissions(directory.toPath(), posixDirectoryPermissions)
    }
}

private fun sealPosixFile(file: File) {
    val _ = runCatching {
        Files.setPosixFilePermissions(file.toPath(), posixFilePermissions)
    }
}

private fun writeBytesAtomically(file: File, bytes: ByteArray) {
    val tmp = File(file.parentFile, "${file.name}.tmp")
    tmp.writeBytes(bytes)
    AtomicFileIo.moveReplace(tmp, file)
    sealPosixFile(file)
}

private fun writeTextAtomically(file: File, text: String) {
    writeBytesAtomically(file, text.encodeToByteArray())
}
