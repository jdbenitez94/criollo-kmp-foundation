package dev.jdbenitez94.criollo.kryptostore

import androidx.datastore.core.DataStore
import dev.jdbenitez94.criollo.kryptostore.crypto.EncryptedStoreHandle

/**
 * [EncryptedStoreHandle] that forces a DataStore rewrite so ciphertext is sealed under the
 * current primary key material after rotation.
 */
public fun <T> DataStore<T>.asEncryptedStoreHandle(): EncryptedStoreHandle = EncryptedStoreHandle {
    updateData { it }
}
