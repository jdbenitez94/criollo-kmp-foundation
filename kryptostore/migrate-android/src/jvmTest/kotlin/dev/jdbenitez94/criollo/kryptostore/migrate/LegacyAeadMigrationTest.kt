package dev.jdbenitez94.criollo.kryptostore.migrate

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.ENCRYPTED_BLOB_MAGIC
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.api.expectThrows
import strikt.assertions.isEqualTo

class LegacyAeadMigrationTest {
    @Test
    fun `when decrypt unenveloped then round trips tink aead blob`() = runTest {
        AeadConfig.register()
        val aead = KeysetHandle.newBuilder()
            .addEntry(KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM).withRandomId().makePrimary())
            .build()
            .getPrimitive(com.google.crypto.tink.RegistryConfiguration.get(), Aead::class.java)
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = aead.encrypt(message, associatedData)

            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = aead.decrypt(message, associatedData)
        }
        val plain = "migrate-me".encodeToByteArray()
        val aad = "aad".encodeToByteArray()
        val blob = cipher.encrypt(plain, aad)

        val recovered = LegacyAeadMigration.decryptUnenveloped(cipher, blob, aad)
        expectThat(recovered.decodeToString()).isEqualTo("migrate-me")
    }

    @Test
    fun `when decrypt unenveloped then rejects envelope magic`() = runTest {
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
        }
        val enveloped = (ENCRYPTED_BLOB_MAGIC + "x").encodeToByteArray()
        expectThrows<IllegalArgumentException> {
            LegacyAeadMigration.decryptUnenveloped(cipher, enveloped)
        }
    }

    @Test
    fun `when decrypt unenveloped then rejects empty ciphertext`() = runTest {
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
        }
        expectThrows<IllegalArgumentException> {
            LegacyAeadMigration.decryptUnenveloped(cipher, byteArrayOf())
        }
    }

    @Test
    fun `when decrypt unenveloped then allows shorter than magic prefix`() = runTest {
        val cipher = object : Cipher {
            override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
            override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
        }
        val shortBlob = byteArrayOf(0x01)
        val recovered = LegacyAeadMigration.decryptUnenveloped(cipher, shortBlob)
        expectThat(recovered.toList()).isEqualTo(shortBlob.toList())
    }
}
