package dev.jdbenitez94.criollo.kryptostore.migrate

/**
 * Android-oriented migration helpers live in commonMain ([LegacyAeadMigration]).
 * Prefer this artifact only from Android/JVM apps migrating off unenveloped AEAD blobs.
 */
@Suppress("unused")
public object KryptostoreMigrateAndroid
