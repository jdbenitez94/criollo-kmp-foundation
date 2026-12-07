package dev.jdbenitez94.criollo.kryptostore.serializers

import kotlinx.browser.localStorage

internal actual fun quarantineNamedWebStore(storeKey: String) {
    if (storeKey.isBlank()) return
    val corruptKey = "$storeKey$CORRUPT_SUFFIX"
    val _ = runCatching {
        val payload = localStorage.getItem(storeKey) ?: return
        localStorage.setItem(corruptKey, payload)
        localStorage.removeItem(storeKey)
    }
}

private const val CORRUPT_SUFFIX = ".corrupt"
