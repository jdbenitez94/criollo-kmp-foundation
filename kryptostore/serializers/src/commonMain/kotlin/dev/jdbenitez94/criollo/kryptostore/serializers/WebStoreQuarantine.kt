package dev.jdbenitez94.criollo.kryptostore.serializers

/** Best-effort quarantine for web `localStorage` preferences keys. IndexedDB proto quarantine is app/async. */
internal expect fun quarantineNamedWebStore(storeKey: String)
