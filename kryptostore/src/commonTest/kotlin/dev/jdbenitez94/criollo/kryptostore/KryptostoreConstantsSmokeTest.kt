package dev.jdbenitez94.criollo.kryptostore

import dev.jdbenitez94.criollo.kryptostore.crypto.ENCRYPTED_BLOB_MAGIC
import kotlin.test.Test
import kotlin.test.assertTrue

class KryptostoreConstantsSmokeTest {
    @Test
    fun `when encrypted blob magic then is non blank`() {
        assertTrue(ENCRYPTED_BLOB_MAGIC.isNotBlank())
    }
}
