package dev.jdbenitez94.criollo.kryptostore.crypto

internal expect suspend fun aesGcmEncrypt(
    key: ByteArray,
    plaintext: ByteArray,
    associatedData: ByteArray?,
): ByteArray

internal expect suspend fun aesGcmDecrypt(
    key: ByteArray,
    ciphertext: ByteArray,
    associatedData: ByteArray?,
): ByteArray

internal class AesGcmCipher(private val keyProvider: suspend () -> ByteArray) : Cipher {
    public override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        val key = keyProvider()
        return aesGcmEncrypt(key, message, associatedData)
    }

    public override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        val key = keyProvider()
        return aesGcmDecrypt(key, message, associatedData)
    }
}
