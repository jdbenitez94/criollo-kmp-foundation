package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal expect suspend fun aesGcmEncrypt(
    key: ByteArray,
    plaintext: ByteArray,
    associatedData: ByteArray?,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): ByteArray

internal expect suspend fun aesGcmDecrypt(
    key: ByteArray,
    ciphertext: ByteArray,
    associatedData: ByteArray?,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
): ByteArray

internal class AesGcmCipher(private val keyProvider: suspend () -> ByteArray) : Cipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        val key = keyProvider()
        return aesGcmEncrypt(key, message, associatedData)
    }

    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray {
        val key = keyProvider()
        return aesGcmDecrypt(key, message, associatedData)
    }
}
