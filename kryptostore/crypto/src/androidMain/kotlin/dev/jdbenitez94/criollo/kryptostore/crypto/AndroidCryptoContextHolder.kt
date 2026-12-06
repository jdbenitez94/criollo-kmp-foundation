package dev.jdbenitez94.criollo.kryptostore.crypto

import android.content.Context

/**
 * Holds the application [Context] required by Android's [createPlatformCryptoStack]
 * to access Keystore-backed `SharedPreferences`.
 *
 * Initialized automatically by `KryptostoreAndroid.initialize(context)` or directly via [init].
 */
public object AndroidCryptoContextHolder {
    @Suppress("StaticFieldLeak")
    private lateinit var context: Context

    public val applicationContext: Context
        get() = context

    public fun init(context: Context) {
        this.context = context.applicationContext ?: context
    }
}
