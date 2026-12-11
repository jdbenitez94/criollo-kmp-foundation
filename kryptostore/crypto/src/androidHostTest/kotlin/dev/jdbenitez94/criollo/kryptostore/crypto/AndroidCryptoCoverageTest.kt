@file:OptIn(dev.jdbenitez94.criollo.annotations.InternalCriolloApi::class)

package dev.jdbenitez94.criollo.kryptostore.crypto

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.subtle.AesGcmJce
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class AndroidCryptoCoverageTest {
    @Test
    fun `when application context before init then throws`() {
        val field = AndroidCryptoContextHolder::class.java.getDeclaredField("contextRef").apply {
            isAccessible = true
        }
        val previous = field.get(AndroidCryptoContextHolder)
        try {
            field.set(AndroidCryptoContextHolder, null)
            assertFailsWith<IllegalStateException> {
                AndroidCryptoContextHolder.applicationContext
            }
            field.set(AndroidCryptoContextHolder, java.lang.ref.WeakReference<Context>(null))
            assertFailsWith<IllegalStateException> {
                AndroidCryptoContextHolder.applicationContext
            }
        } finally {
            if (previous != null) {
                field.set(AndroidCryptoContextHolder, previous)
            }
        }
    }

    @Test
    fun `when application context then null falls back to context`() {
        val context = object : ContextWrapper(null) {
            override fun getApplicationContext(): Context? = null
            override fun getSharedPreferences(name: String, mode: Int) = MemoryContext().getSharedPreferences(name, mode)
        }
        AndroidCryptoContextHolder.init(context)
        assertSame(AndroidCryptoContextHolder.applicationContext, context)
    }

    @Test
    fun `when context holder then keeps application context`() {
        val context = MemoryContext()
        AndroidCryptoContextHolder.init(context)
        val held = AndroidCryptoContextHolder.applicationContext
        assertSame(held, context)
        assertSame(AndroidCryptoContextHolder.applicationContext, held)
    }

    /**
     * Host coverage for Tink keyset + EncryptedSharedPreferences persistence.
     * [AndroidCryptoTestSeams.androidMasterAeadFactory] is swapped for an in-memory AEAD so this does not exercise
     * Android Keystore (`AndroidKeystoreMasterAeadFactory`); real Keystore paths belong on device.
     */
    @Test
    fun `when tink prefs keyset persistence then round trips with injected master aead`() = runTest {
        AeadConfig.register()
        val context = MemoryContext()
        val master = AesGcmJce(ByteArray(32) { 6 })
        val associatedData = "alias".encodeToByteArray()
        AndroidCryptoContextHolder.init(context)
        val deviceFactory = AndroidCryptoTestSeams.androidMasterAeadFactory
        AndroidCryptoTestSeams.androidMasterAeadFactory = AndroidMasterAeadFactory { master }
        try {
            val stack = createPlatformCryptoStack("platform")
            stack.postRotationInit()
            val bytes = byteArrayOf(9, 2)
            assertContentEquals(bytes, stack.cipher.decrypt(stack.cipher.encrypt(bytes)))
            createAndroidTinkStack("direct").postRotationInit()
        } finally {
            AndroidCryptoTestSeams.androidMasterAeadFactory = deviceFactory
        }
        val first = loadOrCreateKeyset(context, "keys", "primary", master, associatedData)
        val loaded = loadOrCreateKeyset(context, "keys", "primary", master, associatedData)
        val firstProvider = TinkAeadProvider(first)
        firstProvider.initialize()
        val loadedProvider = TinkAeadProvider(loaded)
        loadedProvider.initialize()
        val plaintext = byteArrayOf(3, 1, 4)
        val encrypted = firstProvider.algorithm.encrypt(plaintext, null)
        assertContentEquals(plaintext, loadedProvider.algorithm.decrypt(encrypted, null))
    }

    @Test
    fun `when android rotation then covers stamp and within period paths`() = runTest {
        AeadConfig.register()
        val context = MemoryContext()
        val master = AesGcmJce(ByteArray(32) { 6 })
        val associatedData = "alias".encodeToByteArray()
        AndroidCryptoContextHolder.init(context)
        val loaded = loadOrCreateKeyset(context, "keys", "primary", master, associatedData)
        val loadedProvider = TinkAeadProvider(loaded)
        loadedProvider.initialize()

        val rotationPrefs = context.getSharedPreferences("keys.rotation", Context.MODE_PRIVATE)
        rotationPrefs.edit().clear().apply()
        val rotator = AndroidTimeBasedKeyRotator(
            context,
            loaded,
            loadedProvider,
            master,
            associatedData,
            "primary",
            "keys",
            KeyRotationConfig(rotationPeriod = (-1).milliseconds),
        )
        rotator.commitRotationStamp()
        assertFalse(rotator.rotateKeyIfNeeded())
        assertTrue(rotator.rotateKeyIfNeeded())
        assertTrue(rotationPrefs.getLong(TinkRotationStampKeys.REENCRYPT_PENDING_MS, 0) > 0)
        assertTrue(rotator.rotateKeyIfNeeded())
        rotator.commitRotationStamp()
        rotator.commitRotationStamp()
        loadedProvider.initialize()

        val current = rotationPrefs.getLong(TinkRotationStampKeys.LAST_ROTATION, 0)
        val withinPeriod = AndroidTimeBasedKeyRotator(
            context,
            loaded,
            loadedProvider,
            master,
            associatedData,
            "primary",
            "keys",
        )
        assertTrue(current > 0)
        assertFalse(withinPeriod.rotateKeyIfNeeded())
    }
}

private class MemoryContext : ContextWrapper(null) {
    private val stores = mutableMapOf<String, SharedPreferences>()

    override fun getApplicationContext(): Context = this

    override fun getSharedPreferences(name: String, mode: Int): SharedPreferences = stores.getOrPut(name) { MemoryPreferences() }
}

private class MemoryPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = values.toMap()
    override fun getString(key: String, defValue: String?): String? = values[key] as? String ?: defValue

    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? = (values[key] as? Set<String>) ?: defValues

    override fun getInt(key: String, defValue: Int): Int = values[key] as? Int ?: defValue
    override fun getLong(key: String, defValue: Long): Long = values[key] as? Long ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = values[key] as? Float ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = values[key] as? Boolean ?: defValue
    override fun contains(key: String): Boolean = key in values
    override fun edit(): SharedPreferences.Editor = MemoryEditor(values)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit

    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
}

private class MemoryEditor(private val values: MutableMap<String, Any?>) : SharedPreferences.Editor {
    private val pending = mutableMapOf<String, Any?>()
    private var clear = false

    override fun putString(key: String, value: String?) = apply { pending[key] = value }
    override fun putStringSet(key: String, values: Set<String>?) = apply { pending[key] = values }
    override fun putInt(key: String, value: Int) = apply { pending[key] = value }
    override fun putLong(key: String, value: Long) = apply { pending[key] = value }
    override fun putFloat(key: String, value: Float) = apply { pending[key] = value }
    override fun putBoolean(key: String, value: Boolean) = apply { pending[key] = value }
    override fun remove(key: String) = apply { pending[key] = Removed }
    override fun clear() = apply { clear = true }
    override fun commit(): Boolean {
        applyChanges()
        return true
    }
    override fun apply() = applyChanges()

    private fun applyChanges() {
        if (clear) values.clear()
        pending.forEach { (key, value) ->
            if (value === Removed) values.remove(key) else values[key] = value
        }
    }

    private object Removed
}

class AlgorithmProviderCoverageTest {
    @Test
    fun `when algorithm provider then default getter throws before initialize`() {
        val provider = object : AlgorithmProvider<String> {
            override suspend fun initialize() = Unit
        }
        val error = assertFailsWith<IllegalStateException> {
            provider.algorithm
        }
        assertEquals("Algorithm has not been initialized yet.", error.message)
    }
}
