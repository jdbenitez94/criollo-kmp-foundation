@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.jdbenitez94.criollo.kryptostore.crypto

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise

internal expect object CryptoBindings {
    public fun install()

    public fun ensureKeyring(appId: String): Promise<JsAny?>

    public fun encrypt(
        appId: String,
        plaintextBase64: String,
        associatedDataBase64: String?,
    ): Promise<JsAny?>

    public fun decrypt(
        appId: String,
        ciphertextBase64: String,
        associatedDataBase64: String?,
    ): Promise<JsAny?>

    public fun rotateIfNeeded(
        appId: String,
        periodMs: Double,
        nowMillis: Double,
    ): Promise<JsAny?>

    public fun commitRotationStamp(appId: String): Promise<JsAny?>

    public fun listKeyIds(appId: String): Promise<JsAny?>

    public fun deleteKey(appId: String, keyId: String): Promise<JsAny?>

    public fun getActiveKeyId(appId: String): Promise<JsAny?>
}
