package dev.jdbenitez94.criollo.kryptostore

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.StoreRegistry
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions
import kotlinx.serialization.KSerializer

internal actual fun <T : Any> createNamedEncryptedProtoDataStore(
    cipher: Cipher,
    kSerializer: KSerializer<T>,
    defaultValue: T,
    name: String,
    options: EncryptedStoreOptions,
    migrations: List<DataMigration<T>>,
    registry: StoreRegistry?,
): DataStore<T> = error(
    "StoreLocator.Named (IndexedDB) is only available on JS/Wasm targets.",
)
