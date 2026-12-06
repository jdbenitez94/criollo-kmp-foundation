@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise

internal actual object CryptoBindings {
    private var initialized = false

    private fun ensureInitialized() {
        if (!initialized) {
            evalScript(CRYPTO_INIT_SCRIPT)
            initialized = true
        }
    }

    @Suppress("UnusedParameter")
    private fun evalScript(script: String) {
        js("eval(script)")
    }

    public actual fun install() {
        ensureInitialized()
        js("globalThis.__kryptostore_crypto.install()")
    }

    public actual fun ensureKeyring(appId: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.ensureKeyring(appId)")
    }

    public actual fun encrypt(
        appId: String,
        plaintextBase64: String,
        associatedDataBase64: String?,
    ): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.encrypt(appId, plaintextBase64, associatedDataBase64)")
    }

    public actual fun decrypt(
        appId: String,
        ciphertextBase64: String,
        associatedDataBase64: String?,
    ): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.decrypt(appId, ciphertextBase64, associatedDataBase64)")
    }

    public actual fun rotateIfNeeded(
        appId: String,
        periodMs: Double,
        nowMillis: Double,
    ): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.rotateIfNeeded(appId, periodMs, nowMillis)")
    }

    public actual fun commitRotationStamp(appId: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.commitRotationStamp(appId)")
    }

    public actual fun listKeyIds(appId: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.listKeyIds(appId)")
    }

    public actual fun deleteKey(appId: String, keyId: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.deleteKey(appId, keyId)")
    }

    public actual fun getActiveKeyId(appId: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_crypto.getActiveKeyId(appId)")
    }
}
