package dev.jdbenitez94.criollo.kryptostore.serializers

import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

class StoreLocatorTest {
    @Test
    fun `when platform file and named then factories`() {
        val path = "/tmp/settings.pb".toPath()
        val platform = StoreLocator.platform(producePath = { path }, name = "settings")
        val file = StoreLocator.file { path }
        val named = StoreLocator.named("settings")
        assertIs<StoreLocator.Platform>(platform)
        assertEquals(path, platform.producePath())
        assertEquals("settings", platform.name)
        assertIs<StoreLocator.File>(file)
        assertIs<StoreLocator.Named>(named)
    }

    @Test
    fun `when platform and named reject blank then name`() {
        assertFailsWith<IllegalArgumentException> {
            StoreLocator.platform(producePath = { "/tmp/x".toPath() }, name = "   ")
        }
        assertFailsWith<IllegalArgumentException> {
            StoreLocator.named("   ")
        }
    }

    @Test
    fun `when resolve platform uses file when then uses file storage`() {
        val path = "/tmp/settings.pb".toPath()
        val locator = StoreLocator.platform(producePath = { path }, name = "settings")
        val resolved = locator.resolve(
            onFile = { producePath -> "file:${producePath()}" },
            onNamed = { name -> "named:$name" },
        )
        if (kryptostoreUsesFileStorage) {
            assertTrue(resolved.startsWith("file:"), "expected file routing, got $resolved")
        } else {
            assertEquals("named:settings", resolved)
        }
    }

    @Test
    fun `when resolve named escape then hatch`() {
        val resolved = StoreLocator.named("settings").resolve(
            onFile = { "file" },
            onNamed = { name -> "named:$name" },
        )
        assertEquals("named:settings", resolved)
    }

    @Test
    fun `when resolve file escape then hatch`() {
        val path = "/tmp/settings.pb".toPath()
        val resolved = StoreLocator.file { path }.resolve(
            onFile = { producePath -> "file:${producePath()}" },
            onNamed = { "named" },
        )
        assertEquals("file:$path", resolved)
    }

    @Test
    fun `when resolve platform named then when uses file storage false`() {
        val path = "/tmp/settings.pb".toPath()
        val resolved = StoreLocator.platform(producePath = { path }, name = "settings").resolve(
            usesFileStorage = false,
            onFile = { "file" },
            onNamed = { name -> "named:$name" },
        )
        assertEquals("named:settings", resolved)
    }

    @Test
    fun `when apply default store name to then adopts name from platform and named only when default`() {
        val path = "/tmp/settings.pb".toPath()

        val platformOpts = EncryptedStoreOptions()
        StoreLocator.platform(producePath = { path }, name = "settings").applyDefaultStoreNameTo(platformOpts)
        assertEquals("settings", platformOpts.storeName)

        val customOpts = EncryptedStoreOptions { storeName = "custom" }
        StoreLocator.platform(producePath = { path }, name = "settings").applyDefaultStoreNameTo(customOpts)
        assertEquals("custom", customOpts.storeName)

        val namedOpts = EncryptedStoreOptions()
        StoreLocator.named("prefs").applyDefaultStoreNameTo(namedOpts)
        assertEquals("prefs", namedOpts.storeName)

        val fileOpts = EncryptedStoreOptions()
        StoreLocator.file { path }.applyDefaultStoreNameTo(fileOpts)
        assertEquals("default", fileOpts.storeName)
    }
}
