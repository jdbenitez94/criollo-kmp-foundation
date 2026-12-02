package dev.jdbenitez94.criollo.kryptostore.preferences

import androidx.datastore.core.DataMigration
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.crypto.StoreRegistry
import dev.jdbenitez94.criollo.kryptostore.serializers.EncryptedStoreOptions

internal actual fun createNamedEncryptedPreferencesDataStore(
    cipher: Cipher,
    name: String,
    options: EncryptedStoreOptions,
    migrations: List<DataMigration<Preferences>>,
    registry: StoreRegistry?,
): DataStore<Preferences> = error(
    "StoreLocator.Named (localStorage) is only available on JS/Wasm targets.",
)

internal actual fun createNamedPlainPreferencesDataStore(name: String, migrations: List<DataMigration<Preferences>>): DataStore<Preferences> = error(
    "StoreLocator.Named (localStorage) is only available on JS/Wasm targets.",
)
