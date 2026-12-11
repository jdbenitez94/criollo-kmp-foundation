package dev.jdbenitez94.criollo.kryptostore.preferences

import kotlin.test.Test
import kotlin.test.assertEquals

class PreferencesConstantsSmokeTest {
    @Test
    fun `when preferences pb extension then is stable`() {
        assertEquals("preferences_pb", PREFERENCES_PB_EXTENSION)
    }
}
