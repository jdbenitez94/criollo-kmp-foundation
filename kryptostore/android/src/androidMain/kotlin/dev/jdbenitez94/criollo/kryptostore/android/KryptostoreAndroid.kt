package dev.jdbenitez94.criollo.kryptostore.android

import android.content.Context
import dev.jdbenitez94.criollo.annotations.InternalCriolloApi
import dev.jdbenitez94.criollo.kryptostore.crypto.AndroidCryptoContextHolder
import dev.jdbenitez94.criollo.kryptostore.serializers.installKryptostoreAndroidFilesDir
import okio.Path.Companion.toPath

/**
 * One-time Android setup for KryptoStore crypto and file-backed stores when creating
 * stacks from commonMain (not required for Context property delegates).
 *
 * **This is the only supported public Android entry point.** Call from `Application.onCreate`
 * (or an early ContentProvider). Do not call internal holders or path installers directly.
 */
public object KryptostoreAndroid {
    @OptIn(InternalCriolloApi::class)
    public fun initialize(context: Context) {
        val appContext = context.applicationContext ?: context
        AndroidCryptoContextHolder.init(appContext)
        val filesDir = appContext.filesDir.absolutePath.toPath()
        installKryptostoreAndroidFilesDir(filesDir)
    }
}
