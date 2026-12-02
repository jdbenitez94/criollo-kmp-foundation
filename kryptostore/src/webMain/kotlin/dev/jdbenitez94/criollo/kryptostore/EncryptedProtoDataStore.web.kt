package dev.jdbenitez94.criollo.kryptostore

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.StoreRegistry
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.failClosedCorruptionHandler
import kotlinx.serialization.KSerializer
import okio.Path.Companion.toPath

internal actual fun <T : Any> createNamedEncryptedProtoDataStore(
    cipher: Cipher,
    kSerializer: KSerializer<T>,
    defaultValue: T,
    name: String,
    options: EncryptedStoreOptions,
    migrations: List<DataMigration<T>>,
    registry: StoreRegistry?,
): DataStore<T> {
    val serializer = encryptedProtoSerializer(cipher, kSerializer, defaultValue, options)
    return createEncryptedProtoDataStore(
        storage = IndexedDbStorage(serializer = serializer, name = name),
        migrations = migrations,
        corruptionHandler = failClosedCorruptionHandler(producePath = { name.toPath() }),
        registry = registry,
    )
}
