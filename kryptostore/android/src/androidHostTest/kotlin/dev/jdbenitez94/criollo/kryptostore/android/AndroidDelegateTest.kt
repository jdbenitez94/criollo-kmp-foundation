package dev.jdbenitez94.criollo.kryptostore.android

import android.content.Context
import android.content.ContextWrapper
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import dev.jdbenitez94.criollo.kryptostore.crypto.AndroidCryptoContextHolder
import dev.jdbenitez94.criollo.kryptostore.crypto.Cipher
import dev.jdbenitez94.criollo.kryptostore.serializers.KryptostorePaths
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.contains
import strikt.assertions.isEqualTo
import strikt.assertions.isSameInstanceAs
import java.io.File
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.atomic.AtomicInteger

/** REQ-AND-01..04 — Context delegate singleton semantics (androidHostTest). */
class AndroidDelegateTest {
    @Test
    fun encryptedProtoDataStore_delegateKeysByFileName() {
        val cipher = IdentityCipher()
        val delegate = encryptedProtoDataStore(
            fileName = "settings.pb",
            kSerializer = SampleSettings.serializer(),
            defaultValue = SampleSettings(),
            cipher = { cipher },
        )
        expectThat(delegate.toString()).isEqualTo("ContextDataStoreSingleton(settings.pb)")
    }

    @Test
    fun contextDataStoreSingleton_returnsSameInstance() {
        var creates = 0
        val delegate = ContextDataStoreSingleton("key") {
            creates++
            FakeDataStore
        }
        val first = delegate.getValue(FakeContext, TestProps::unused)
        val second = delegate.getValue(FakeContext, TestProps::unused)
        expectThat(first).isSameInstanceAs(second)
        expectThat(creates).isEqualTo(1)
    }

    @Test
    fun contextDataStoreSingleton_concurrentGet_createsOnce() {
        val creates = AtomicInteger(0)
        val delegate = ContextDataStoreSingleton("concurrent-key") {
            Thread.sleep(5)
            creates.incrementAndGet()
            FakeDataStore
        }
        val barrier = CyclicBarrier(8)
        val threads = (1..8).map {
            Thread {
                barrier.await()
                expectThat(delegate.getValue(FakeContext, TestProps::unused)).isSameInstanceAs(FakeDataStore)
            }.also(Thread::start)
        }
        threads.forEach { it.join() }
        expectThat(creates.get()).isEqualTo(1)
    }

    @Test
    fun encryptedPreferencesDataStore_usesPreferencesPbSuffix() {
        val delegate = encryptedPreferencesDataStore(
            name = "secure",
            cipher = { IdentityCipher() },
        )
        expectThat(delegate.toString()).isEqualTo("ContextDataStoreSingleton(secure.preferences_pb)")
    }

    @Test
    fun plainPreferencesDataStore_usesPreferencesPbSuffix() {
        val delegate = plainPreferencesDataStore(name = "plain")
        expectThat(delegate.toString()).isEqualTo("ContextDataStoreSingleton(plain.preferences_pb)")
    }

    @Test
    fun kryptostoreAndroid_initialize_enables_kryptostorePaths() {
        val files = File.createTempFile("ks-files", null).apply {
            delete()
            mkdirs()
        }
        try {
            val ctx = object : ContextWrapper(null) {
                override fun getApplicationContext(): Context = this
                override fun getFilesDir(): File = files
            }
            KryptostoreAndroid.initialize(ctx)
            expectThat(AndroidCryptoContextHolder.applicationContext).isSameInstanceAs(ctx)
            val path = KryptostorePaths.file(
                "settings.pb",
            )
            expectThat(path.name).isEqualTo("settings.pb")
            expectThat(path.toString()).contains("datastore")
            val nonAppCtx = object : ContextWrapper(null) {
                override fun getApplicationContext(): Context? = null
                override fun getFilesDir(): File = files
            }
            KryptostoreAndroid.initialize(nonAppCtx)
            expectThat(AndroidCryptoContextHolder.applicationContext).isSameInstanceAs(nonAppCtx)
        } finally {
            files.deleteRecursively()
        }
    }

    @Test
    fun encryptedProtoDataStore_readsAndWritesEndToEnd() = runTest {
        withTempContext { ctx ->
            val delegate = encryptedProtoDataStore(
                fileName = "enc_proto.pb",
                kSerializer = SampleSettings.serializer(),
                defaultValue = SampleSettings(),
                cipher = { IdentityCipher() },
            )
            val store = delegate.getValue(ctx, TestProps::unused)
            store.updateData { SampleSettings(theme = "dark") }
            expectThat(store.data.first()).isEqualTo(SampleSettings(theme = "dark"))
        }
    }

    @Test
    fun encryptedPreferencesDataStore_readsAndWritesEndToEnd() = runTest {
        withTempContext { ctx ->
            val key = stringPreferencesKey("token")
            val delegate = encryptedPreferencesDataStore(
                name = "enc_prefs",
                cipher = { IdentityCipher() },
            )
            val store = delegate.getValue(ctx, TestProps::unusedPrefs)
            store.edit { it[key] = "secret" }
            expectThat(store.data.first()[key]).isEqualTo("secret")
        }
    }

    @Test
    fun plainPreferencesDataStore_readsAndWritesEndToEnd() = runTest {
        withTempContext { ctx ->
            val key = stringPreferencesKey("mode")
            val delegate = plainPreferencesDataStore(name = "plain_prefs")
            val store = delegate.getValue(ctx, TestProps::unusedPrefs)
            store.edit { it[key] = "compact" }
            expectThat(store.data.first()[key]).isEqualTo("compact")
        }
    }

    @Test
    fun plainProtoDataStore_readsAndWritesEndToEnd() = runTest {
        withTempContext { ctx ->
            val delegate = plainProtoDataStore(
                fileName = "plain_proto.pb",
                kSerializer = SampleSettings.serializer(),
                defaultValue = SampleSettings(),
            )
            val store = delegate.getValue(ctx, TestProps::unused)
            store.updateData { SampleSettings(theme = "light") }
            expectThat(store.data.first()).isEqualTo(SampleSettings(theme = "light"))
        }
    }
}

private suspend fun withTempContext(ioDispatcher: CoroutineDispatcher = Dispatchers.IO, block: suspend (Context) -> Unit) {
    val files = withContext(ioDispatcher) {
        File.createTempFile("ks-delegate", null).apply {
            delete()
            mkdirs()
        }
    }
    try {
        val ctx = object : ContextWrapper(null) {
            override fun getApplicationContext(): Context = this
            override fun getFilesDir(): File = files
        }
        block(ctx)
    } finally {
        files.deleteRecursively()
    }
}

private object TestProps {
    val unused: DataStore<SampleSettings>? = null
    val unusedPrefs: DataStore<androidx.datastore.preferences.core.Preferences>? = null
}

@Serializable
private data class SampleSettings(val theme: String = "system")

private class IdentityCipher : Cipher {
    override suspend fun encrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
    override suspend fun decrypt(message: ByteArray, associatedData: ByteArray?): ByteArray = message
}

private object FakeDataStore : DataStore<SampleSettings> {
    override val data = flowOf(SampleSettings())
    override suspend fun updateData(transform: suspend (SampleSettings) -> SampleSettings): SampleSettings = transform(SampleSettings())
}

private object FakeContext : ContextWrapper(null) {
    override fun getApplicationContext(): Context = this
}
