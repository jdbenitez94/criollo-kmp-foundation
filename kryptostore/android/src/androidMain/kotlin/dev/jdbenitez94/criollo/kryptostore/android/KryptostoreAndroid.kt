package dev.jdbenitez94.criollo.kryptostore.android

import android.content.Context
import dev.jdbenitez94.criollo.kryptostore.crypto.AndroidCryptoContextHolder
import dev.jdbenitez94.criollo.kryptostore.serializers.installKryptostoreAndroidFilesDir
import okio.Path.Companion.toPath

/**
 * One-time Android setup for [AndroidCryptoContextHolder] and
 * [dev.jdbenitez94.criollo.kryptostore.serializers.KryptostorePaths]
 * when creating crypto stacks and stores from commonMain (not required for Context property delegates).
 *
 * Call from `Application.onCreate` (or an early ContentProvider).
 */
public object KryptostoreAndroid {
    public fun initialize(context: Context) {
        val appContext = context.applicationContext ?: context
        AndroidCryptoContextHolder.init(appContext)
        val filesDir = appContext.filesDir.absolutePath.toPath()
        installKryptostoreAndroidFilesDir(filesDir)
    }
}
