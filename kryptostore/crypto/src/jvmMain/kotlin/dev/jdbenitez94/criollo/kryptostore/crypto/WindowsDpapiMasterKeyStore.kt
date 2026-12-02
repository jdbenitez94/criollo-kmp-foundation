package dev.jdbenitez94.criollo.kryptostore.crypto

import com.sun.jna.Memory
import com.sun.jna.Native
import com.sun.jna.platform.win32.WinCrypt
import java.io.File
import java.security.SecureRandom

internal class WindowsDpapiMasterKeyStore(private val appId: String) : JvmSecureMasterKeyStore {
    override fun readOrCreate(account: String): ByteArray {
        val crypt = JvmCryptoTestSeams.windowsCrypt32Override ?: loadCrypt32()
        val keyFile = File(System.getProperty("user.home"), ".kryptostore/$appId/crypto/$account.dpapi")
        keyFile.parentFile.mkdirs()
        if (keyFile.exists()) {
            return unprotect(crypt, keyFile.readBytes())
        }
        val generated = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val inBlob = WinCrypt.DATA_BLOB().also {
            val memory = Memory(generated.size.toLong()).also { m -> m.write(0, generated, 0, generated.size) }
            it.cbData = generated.size
            it.pbData = memory
        }
        val outBlob = WinCrypt.DATA_BLOB()
        require(crypt.CryptProtectData(inBlob, "criollo", null, null, null, 0, outBlob)) {
            "CryptProtectData failed (GetLastError=${Native.getLastError()})"
        }
        val sealed = outBlob.pbData.getByteArray(0, outBlob.cbData)
        val tmp = File(keyFile.parentFile, "${keyFile.name}.tmp")
        tmp.writeBytes(sealed)
        AtomicFileIo.moveReplace(tmp, keyFile)
        return generated
    }

    private fun unprotect(crypt: WindowsCrypt32Library, sealed: ByteArray): ByteArray {
        val inBlob = WinCrypt.DATA_BLOB().also {
            val memory = Memory(sealed.size.toLong()).also { m -> m.write(0, sealed, 0, sealed.size) }
            it.cbData = sealed.size
            it.pbData = memory
        }
        val outBlob = WinCrypt.DATA_BLOB()
        require(crypt.CryptUnprotectData(inBlob, null, null, null, null, 0, outBlob)) {
            "CryptUnprotectData failed (GetLastError=${Native.getLastError()})"
        }
        val plain = outBlob.pbData.getByteArray(0, outBlob.cbData)
        require(plain.size == 32) { "DPAPI master key must be 32 bytes, got ${plain.size}" }
        return plain
    }

    private fun loadCrypt32(): WindowsCrypt32Library = Native.load("Crypt32", WindowsCrypt32Library::class.java)
}
