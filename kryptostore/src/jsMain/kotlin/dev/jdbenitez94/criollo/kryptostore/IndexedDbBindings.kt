@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.jdbenitez94.criollo.kryptostore

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.JsAny
import kotlin.js.Promise

internal actual object IndexedDbBindings {
    private var initialized = false

    private fun ensureInitialized() {
        if (!initialized) {
            js(INDEXED_DB_INIT_SCRIPT)
            initialized = true
        }
    }

    actual fun install() {
        ensureInitialized()
        js("globalThis.__kryptostore_idb.install()")
    }

    actual fun read(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.read(name)")
    }

    actual fun write(name: String, payloadBase64: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.write(name, payloadBase64)")
    }

    actual fun version(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.version(name)")
    }

    actual fun incrementVersion(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.incrementVersion(name)")
    }

    actual fun lock(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.lock(name)")
    }

    actual fun tryLock(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.tryLock(name)")
    }

    actual fun unlock(name: String): Promise<JsAny?> {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.unlock(name)")
    }

    actual fun subscribe(name: String, onUpdate: () -> Unit): () -> Unit {
        ensureInitialized()
        return js("globalThis.__kryptostore_idb.subscribe(name, onUpdate)")
    }
}
