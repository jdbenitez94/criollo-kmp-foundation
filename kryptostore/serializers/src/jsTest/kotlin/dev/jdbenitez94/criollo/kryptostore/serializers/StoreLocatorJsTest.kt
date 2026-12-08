package dev.jdbenitez94.criollo.kryptostore.serializers

import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** Platform routing uses Named when file storage is unavailable (JS/Wasm). */
class StoreLocatorJsTest {
    @Test
    fun `when resolve platform uses named then when not file storage`() {
        assertFalse(kryptostoreUsesFileStorage)
        val locator = StoreLocator.platform(
            producePath = { "/unused".toPath() },
            name = "web-settings",
        )
        val resolved = locator.resolve(
            onFile = { "file" },
            onNamed = { name -> "named:$name" },
        )
        assertEquals("named:web-settings", resolved)
    }
}
