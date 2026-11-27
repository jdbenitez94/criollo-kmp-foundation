@file:OptIn(ExperimentalWasmJsInterop::class)

package io.github.jdbenitez94.criollo.kmp.foundation.kryptostore

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise

internal expect object IndexedDbBindings {
    public fun install()

    public fun read(name: String): Promise<JsAny?>

    public fun write(name: String, payloadBase64: String): Promise<JsAny?>

    public fun version(name: String): Promise<JsAny?>

    public fun incrementVersion(name: String): Promise<JsAny?>

    public fun lock(name: String): Promise<JsAny?>

    public fun tryLock(name: String): Promise<JsAny?>

    public fun unlock(name: String): Promise<JsAny?>
}
