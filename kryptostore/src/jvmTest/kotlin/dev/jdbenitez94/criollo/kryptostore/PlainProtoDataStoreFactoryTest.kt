package dev.jdbenitez94.criollo.kryptostore

import dev.jdbenitez94.criollo.kryptostore.serializers.ProtoOkioSerializer
import dev.jdbenitez94.criollo.kryptostore.serializers.StoreLocator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import okio.Path.Companion.toPath
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue
import java.nio.file.Files as PlainTempFiles
import okio.Buffer as PlainProtoBuffer

/** File path and plain typed StoreLocator API checks. */
class PlainProtoDataStoreFactoryTest {
    @Test
    fun `when platform locator create and update data round trip then without cipher`() = runTest {
        val dir = PlainTempFiles.createTempDirectory("kryptostore-plain").toFile()
        try {
            val path = dir.resolve("ui-settings.pb").absolutePath.toPath()
            val store = createPlainProtoDataStore(
                kSerializer = PlainSample.serializer(),
                defaultValue = PlainSample(),
                locator = StoreLocator.platform(producePath = { path }, name = "ui-settings"),
            )
            assertEquals(PlainSample(), store.data.first())
            store.updateData { PlainSample(theme = "dark") }
            assertEquals(PlainSample(theme = "dark"), store.data.first())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when produce path convenience matches file then locator`() = runTest {
        val dir = PlainTempFiles.createTempDirectory("kryptostore-plain-path").toFile()
        try {
            val path = dir.resolve("ui-settings.pb").absolutePath.toPath()
            val store = createPlainProtoDataStore(
                kSerializer = PlainSample.serializer(),
                defaultValue = PlainSample(),
                producePath = { path },
            )
            store.updateData { PlainSample(theme = "light") }
            assertEquals(PlainSample(theme = "light"), store.data.first())
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `when named locator on jvm then fails closed`() {
        assertFails {
            createPlainProtoDataStore(
                kSerializer = PlainSample.serializer(),
                defaultValue = PlainSample(),
                locator = StoreLocator.named("ui-settings"),
            )
        }
    }

    @Test
    fun `when plain proto serializer then round trips without envelope`() = runTest {
        val serializer: ProtoOkioSerializer<PlainSample> = plainProtoSerializer(
            PlainSample.serializer(),
            PlainSample(),
        )
        val buffer = PlainProtoBuffer()
        serializer.writeTo(PlainSample(theme = "light"), buffer)
        val bytes = buffer.readByteArray()
        assertTrue(bytes.isNotEmpty())
        assertEquals(PlainSample(theme = "light"), serializer.readFrom(PlainProtoBuffer().write(bytes)))
    }

    @Test
    fun `when create plain storage only then uses defaults`() = runTest {
        val dir = PlainTempFiles.createTempDirectory("kryptostore-plain-storage").toFile()
        try {
            val path = dir.resolve("ui-settings.pb").absolutePath.toPath()
            val store = createPlainProtoDataStore(
                storage = androidx.datastore.core.okio.OkioStorage(
                    fileSystem = okio.FileSystem.SYSTEM,
                    serializer = plainProtoSerializer(PlainSample.serializer(), PlainSample()),
                    producePath = { path },
                ),
            )
            store.updateData { PlainSample(theme = "storage") }
            assertEquals(PlainSample(theme = "storage"), store.data.first())
        } finally {
            dir.deleteRecursively()
        }
    }
}

@Serializable
private data class PlainSample(val theme: String = "system")
