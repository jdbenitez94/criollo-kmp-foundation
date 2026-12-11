package dev.jdbenitez94.criollo.kryptostore.crypto

import android.content.Context
import dev.jdbenitez94.criollo.annotations.InternalCriolloApi
import java.lang.ref.WeakReference

/**
 * Holds the application [Context] required by Android's [createPlatformCryptoStack]
 * to access Keystore-backed `SharedPreferences`.
 *
 * **Not** stable end-user API. Call [dev.jdbenitez94.criollo.kryptostore.android.KryptostoreAndroid.initialize]
 * from `Application.onCreate` instead of using this holder directly.
 */
@InternalCriolloApi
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
