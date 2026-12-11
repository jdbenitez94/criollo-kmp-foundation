package dev.jdbenitez94.criollo.kryptostore.serializers

import dev.jdbenitez94.criollo.annotations.InternalCriolloApi
import okio.FileSystem
import okio.Path

/**
 * Application [filesDir] root set by kryptostore-android [dev.jdbenitez94.criollo.kryptostore.android.KryptostoreAndroid.initialize].
 *
 * Public across modules for the android-delegates artifact; marked [InternalCriolloApi] so
 * consumers must use the facade instead of installing paths directly.
 */
@InternalCriolloApi
@Volatile
public var kryptostoreAndroidFilesDir: Path? = null

internal actual fun resolveDataStoreFile(fileName: String): Path {
    @OptIn(InternalCriolloApi::class)
    val filesDir = kryptostoreAndroidFilesDir
        ?: error(
            "KryptostorePaths.file requires KryptostoreAndroid.initialize(context) " +
                "before use on Android (or use encryptedProtoDataStore / plainProtoDataStore delegates).",
        )
    val dir = filesDir / "datastore"
    FileSystem.SYSTEM.createDirectories(dir)
    return dir / fileName
}

/** Installs the Android application files directory used by [KryptostorePaths.file]. */
@InternalCriolloApi
public fun installKryptostoreAndroidFilesDir(directory: Path) {
    kryptostoreAndroidFilesDir = directory
}
