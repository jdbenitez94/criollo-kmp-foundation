package dev.jdbenitez94.criollo.kryptostore.serializers

import androidx.datastore.core.CorruptionException
import kotlinx.coroutines.test.runTest
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FailClosedCorruptionHandlerTest {
    private val fakeFileSystem = FakeFileSystem()
    private val path = "/tmp/settings.pb".toPath()

    @AfterEach
    fun closeFakeFileSystem() {
        fakeFileSystem.close()
    }

    @Test
    fun `when handle corruption then quarantines file and rethrows`() = runTest {
        fakeFileSystem.createDirectories(path.parent!!)
        fakeFileSystem.write(path) { writeUtf8("corrupt-bytes") }

        val handler = failClosedCorruptionHandler<Unit>(
            producePath = { path },
            fileSystem = { fakeFileSystem },
        )
        val original = CorruptionException("boom")

        val thrown = assertFailsWith<CorruptionException> {
            handler.handleCorruption(original)
        }
        assertEquals(thrown.message, original.message)
        assertFalse(fakeFileSystem.exists(path))
        assertTrue(fakeFileSystem.exists("/tmp/settings.pb.corrupt".toPath()))
    }

    @Test
    fun `when omits file system arg then uses platform fs`() = runTest {
        val handler = failClosedCorruptionHandler<Unit>(producePath = { path })
        // Handler is created with default fileSystem lambda; invoking with missing file is a no-op quarantine.
        val original = CorruptionException("missing")
        val thrown = assertFailsWith<CorruptionException> {
            handler.handleCorruption(original)
        }
        assertEquals(thrown.message, original.message)
    }

    @Test
    fun `when null file system then no op`() {
        quarantineCorruptFile(path, fileSystem = null)
        // no throw
    }

    @Test
    fun `when missing file then no op`() {
        quarantineCorruptFile(path, fakeFileSystem)
        assertFalse(fakeFileSystem.exists(path))
    }

    @Test
    fun `when missing file default file system arg then no op`() {
        // Exercises default fileSystem= parameter and early-return when path is absent.
        quarantineCorruptFile("/tmp/definitely-missing-kryptostore.pb".toPath())
    }

    @Test
    fun `when replaces existing corrupt file then passes`() {
        fakeFileSystem.createDirectories(path.parent!!)
        fakeFileSystem.write(path) { writeUtf8("corrupt-bytes") }
        fakeFileSystem.write("/tmp/settings.pb.corrupt".toPath()) { writeUtf8("old-corrupt") }
        quarantineCorruptFile(path, fakeFileSystem)
        assertFalse(fakeFileSystem.exists(path))
        assertTrue(fakeFileSystem.exists("/tmp/settings.pb.corrupt".toPath()))
    }

    @Test
    fun `when swallows atomic move failure then passes`() {
        fakeFileSystem.createDirectories(path.parent!!)
        fakeFileSystem.write(path) { writeUtf8("corrupt-bytes") }
        val failingMoveFs = object : okio.ForwardingFileSystem(fakeFileSystem) {
            override fun atomicMove(source: okio.Path, target: okio.Path): Unit = throw okio.IOException("atomicMove failed")
        }
        quarantineCorruptFile(path, failingMoveFs)
        assertTrue(fakeFileSystem.exists(path))
    }
}
