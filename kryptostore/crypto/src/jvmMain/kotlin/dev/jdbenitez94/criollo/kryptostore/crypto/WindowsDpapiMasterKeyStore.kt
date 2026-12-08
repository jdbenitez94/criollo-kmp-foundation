package dev.jdbenitez94.criollo.kryptostore.crypto

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.platform.win32.WinCrypt
import java.io.File
import java.security.SecureRandom

internal class WindowsDpapiMasterKeyStore(private val appId: String) : JvmSecureMasterKeyStore {
    private val createLock = Any()

    override fun readOrCreate(account: String): ByteArray = synchronized(createLock) {
        val crypt = JvmCryptoTestSeams.windowsCrypt32Override ?: loadCrypt32()
        val keyFile = File(System.getProperty("user.home"), ".kryptostore/$appId/crypto/$account.dpapi")
        keyFile.parentFile.mkdirs()
        if (keyFile.exists()) {
            return unprotect(crypt, keyFile.readBytes())
        }
        val generated = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val inMemory = Memory(generated.size.toLong()).also { m -> m.write(0, generated, 0, generated.size) }
        val inBlob = WinCrypt.DATA_BLOB().also {
            it.cbData = generated.size
            it.pbData = inMemory
        }
        val outBlob = WinCrypt.DATA_BLOB()
        val sealed = try {
            require(crypt.CryptProtectData(inBlob, "criollo", null, null, null, CRYPTPROTECT_UI_FORBIDDEN, outBlob)) {
                "CryptProtectData failed (GetLastError=${Native.getLastError()})"
            }
            outBlob.pbData.getByteArray(0, outBlob.cbData)
        } finally {
            inMemory.clear()
            freeOutBlob(outBlob, zeroPlaintext = false)
        }
        val tmp = File(keyFile.parentFile, "${keyFile.name}.tmp")
        tmp.writeBytes(sealed)
        AtomicFileIo.moveReplace(tmp, keyFile)
        generated
    }

    private fun unprotect(crypt: WindowsCrypt32Library, sealed: ByteArray): ByteArray {
        val inMemory = Memory(sealed.size.toLong()).also { m -> m.write(0, sealed, 0, sealed.size) }
        val inBlob = WinCrypt.DATA_BLOB().also {
            it.cbData = sealed.size
            it.pbData = inMemory
        }
        val outBlob = WinCrypt.DATA_BLOB()
        val plain = try {
            require(crypt.CryptUnprotectData(inBlob, null, null, null, null, CRYPTPROTECT_UI_FORBIDDEN, outBlob)) {
                "CryptUnprotectData failed (GetLastError=${Native.getLastError()})"
            }
            outBlob.pbData.getByteArray(0, outBlob.cbData)
        } finally {
            freeOutBlob(outBlob, zeroPlaintext = true)
        }
        require(plain.size == 32) { "DPAPI master key must be 32 bytes, got ${plain.size}" }
        return plain
    }

    private fun freeOutBlob(outBlob: WinCrypt.DATA_BLOB, zeroPlaintext: Boolean) {
        val ptr = outBlob.pbData ?: return
        if (zeroPlaintext && outBlob.cbData > 0) {
            ptr.clear(outBlob.cbData.toLong())
        }
        JvmCryptoTestSeams.freeLocalMemory(ptr)
    }

    private fun loadCrypt32(): WindowsCrypt32Library = Native.load("Crypt32", WindowsCrypt32Library::class.java)

    private companion object {
        const val CRYPTPROTECT_UI_FORBIDDEN = 0x1
    }
}
