package dev.jdbenitez94.criollo.kryptostore.crypto

import android.content.Context
import java.lang.ref.WeakReference

/**
 * Holds the application [Context] required by Android's [createPlatformCryptoStack]
 * to access Keystore-backed `SharedPreferences`.
 *
 * Initialized automatically by `KryptostoreAndroid.initialize(context)` or directly via [init].
 */
public object AndroidCryptoContextHolder {
    @Volatile
    private var contextRef: WeakReference<Context>? = null

    public val applicationContext: Context
        get() = contextRef?.get()
            ?: error("AndroidCryptoContextHolder.init(context) must be called before accessing applicationContext.")

    public fun init(context: Context) {
        contextRef = WeakReference(context.applicationContext ?: context)
    }
}
