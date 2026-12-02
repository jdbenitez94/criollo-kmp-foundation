package dev.jdbenitez94.criollo.kryptostore.serializers

import kotlinx.browser.localStorage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** REQ-COR-01 — web preferences quarantine (A-05). */
class WebStoreQuarantineJsTest {
    @Test
    fun quarantineNamedWebStore_movesPayloadToCorruptSuffix() {
        val key = "kryptostore-quarantine-${kotlin.random.Random.nextInt()}"
        localStorage.setItem(key, "payload")
        quarantineNamedWebStore(key)
        assertNull(localStorage.getItem(key))
        assertEquals("payload", localStorage.getItem("$key.corrupt"))
        localStorage.removeItem("$key.corrupt")
    }
}
