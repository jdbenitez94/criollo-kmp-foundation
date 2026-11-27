package dev.jdbenitez94.criollo.kryptostore.preferences

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.WebLocalStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.StoreRegistry
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions
import dev.jdbenitez94.criollo.kryptostore.serializers.failClosedCorruptionHandler
import okio.Path.Companion.toPath

internal actual fun createNamedEncryptedPreferencesDataStore(
    cipher: Cipher,
    name: String,
    options: EncryptedStoreOptions,
    migrations: List<DataMigration<Preferences>>,
    registry: StoreRegistry?,
): DataStore<Preferences> {
    val serializer = encryptedPreferencesSerializer(cipher, options)
    return createEncryptedPreferencesDataStore(
        storage = WebLocalStorage(serializer = serializer, name = name),
        migrations = migrations,
        corruptionHandler = failClosedCorruptionHandler(producePath = { name.toPath() }),
        registry = registry,
    )
}

internal actual fun createNamedPlainPreferencesDataStore(name: String, migrations: List<DataMigration<Preferences>>): DataStore<Preferences> = PreferenceDataStoreFactory.create(
    storage = WebLocalStorage(serializer = PreferencesSerializer, name = name),
    migrations = migrations,
)
