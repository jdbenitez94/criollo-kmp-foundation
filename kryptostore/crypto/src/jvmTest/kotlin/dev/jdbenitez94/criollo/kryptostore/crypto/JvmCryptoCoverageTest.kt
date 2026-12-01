package dev.jdbenitez94.criollo.kryptostore.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.subtle.AesGcmJce
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.nio.file.Files
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class JvmCryptoCoverageTest {
    @Test
    fun rawAes_helpersCoverAadAndNoAad() = runTest {
        val key = randomAes256Key()
        assertEquals(32, key.size)
        val plain = "raw-aes".encodeToByteArray()

        val withoutAad = aesGcmEncrypt(key, plain, null)
        assertContentEquals(plain, aesGcmDecrypt(key, withoutAad, null))
        val withAad = aesGcmEncrypt(key, plain, byteArrayOf(4))
        assertContentEquals(plain, aesGcmDecrypt(key, withAad, byteArrayOf(4)))
        assertFails { aesGcmDecrypt(key, withAad, byteArrayOf(9)) }
    }

    @Test
    fun tinkHelpers_providerAndCipherExerciseAllInitializationPaths() = runTest {
        AeadConfig.register()
        val first = KeysetHandle.generateNew(PredefinedAeadParameters.AES256_GCM)
        val provider = TinkAeadProvider(first)
        // Concurrent first-time init hits the inner double-check after the winner finishes.
        (1..8).map { async { provider.initialize() } }.awaitAll()
        provider.initialize()

        val cipher = TinkCipher(provider, Dispatchers.Unconfined)
        val plain = byteArrayOf(1, 2, 3)
        val encrypted = cipher.encrypt(plain, null)
        assertContentEquals(plain, cipher.decrypt(encrypted, null))

        val rotated = first.withRotatedAes256GcmPrimary()
        val master: Aead = AesGcmJce(ByteArray(32) { 5 })
        val serialized = rotated.serializeEncryptedKeyset(master, byteArrayOf(8))
        assertTrue(serialized.isNotEmpty())
        provider.replaceKeyset(rotated)
        (1..4).map { async { provider.initialize() } }.awaitAll()

        assertTrue(isWithinRotationPeriod(10, 11, 1))
        assertFalse(isWithinRotationPeriod(0, 1, 10))
        assertTrue(isUnsetRotationStamp(0))
        assertFalse(isUnsetRotationStamp(1))
    }

    @Test
    fun streamingCipher_roundTripsWithoutAssociatedData() = runTest {
        val cipher = createStreamingAeadCipher(Dispatchers.Unconfined)
        val plain = ByteArray(8_193) { it.toByte() }
        assertContentEquals(plain, cipher.decrypt(cipher.encrypt(plain, null), null))
    }

    @Test
    fun posixStore_createsReadsAndFailsClosedOnMalformedKey() = runTest {
        withTemporaryHome("posix") {
            val store = PosixSealedFileMasterKeyStore("coverage")
            val first = store.readOrCreate("master")
            assertContentEquals(first, store.readOrCreate("master"))

            val keyFile = resolve(".kryptostore/coverage/crypto/master.key")
            keyFile.writeText("bad")
            assertFailsWith<IllegalArgumentException> { store.readOrCreate("master") }
        }
    }

    @Test
    fun jvmStack_coversCreateLoadStampAndRotationPaths() = runTest {
        withTemporaryHome("stack") {
            val appId = "coverage"
            val fresh = createJvmTinkStack(appId)
            fresh.postRotationInit()
            assertFalse(fresh.keyRotator.rotateKeyIfNeeded())

            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            rotation.delete()
            val unstamped = createPlatformCryptoStack(appId)
            assertFalse(unstamped.keyRotator.rotateKeyIfNeeded())

            rotation.writeText("1")
            val due = createJvmTinkStack(
                appId,
                KeyRotationConfig(rotationPeriod = 1.milliseconds),
            )
            assertTrue(due.keyRotator.rotateKeyIfNeeded())
            due.postRotationInit()

            rotation.writeText("not-a-number")
            val malformed = createJvmTinkStack(
                appId,
                KeyRotationConfig(rotationPeriod = 1.milliseconds),
            )
            // Malformed stamp parses as 0 → treated as unset / overdue depending on helpers.
            malformed.keyRotator.rotateKeyIfNeeded()

            val message = "persisted".encodeToByteArray()
            val encrypted = due.cipher.encrypt(message)
            assertContentEquals(message, due.cipher.decrypt(encrypted))
        }
    }

    @Test
    fun masterKeySelection_coversPosixAndMacSelection() {
        val original = System.getProperty("os.name")
        try {
            System.setProperty("os.name", "Linux")
            assertTrue(JvmSecureMasterKeyStore.current("linux") is PosixSealedFileMasterKeyStore)
            System.setProperty("os.name", "Mac OS X")
            assertTrue(JvmSecureMasterKeyStore.current("mac") === MacOsKeychainMasterKeyStore)
        } finally {
            System.setProperty("os.name", original)
        }
    }

    @Test
    fun registry_contentionFailsFastForLifecycleMutations() = runTest {
        val registry = StoreRegistry()
        val mutexField = StoreRegistry::class.java.getDeclaredField("mutex").apply { isAccessible = true }
        val mutex = mutexField.get(registry) as Mutex
        val handle = EncryptedStoreHandle {}
        mutex.lock()
        try {
            assertFailsWith<IllegalStateException> { registry.register(handle) }
            assertFailsWith<IllegalStateException> { registry.unregister(handle) }
            assertFailsWith<IllegalStateException> { registry.size() }
        } finally {
            mutex.unlock()
        }
    }

    @Test
    fun jvmStack_loadsExistingNonemptyKeyset() = runTest {
        withTemporaryHome("reload") {
            val appId = "reload-coverage"
            val first = createJvmTinkStack(appId)
            first.postRotationInit()
            val message = "persist-me".encodeToByteArray()
            val encrypted = first.cipher.encrypt(message)

            val reloaded = createJvmTinkStack(appId)
            reloaded.postRotationInit()
            assertContentEquals(message, reloaded.cipher.decrypt(encrypted))
        }
    }

    @Test
    fun jvmRotation_missingRotationFile_treatsLastRotationAsZero() = runTest {
        withTemporaryHome("rotation-missing") {
            val appId = "rotation-missing"
            val stack = createJvmTinkStack(
                appId,
                KeyRotationConfig(rotationPeriod = 1.milliseconds),
            )
            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            assertTrue(rotation.exists())
            rotation.delete()
            // Missing file → takeIf false → ?: 0L on the same rotator instance.
            stack.keyRotator.rotateKeyIfNeeded()
        }
    }

    @Test
    fun macKeychain_roundTripsOnMacOs() {
        if (!System.getProperty("os.name").contains("Mac", ignoreCase = true)) return
        val account = "kryptostore-crypto-coverage-test"
        val first = MacOsKeychainMasterKeyStore.readOrCreate(account)
        assertEquals(32, first.size)
        assertContentEquals(first, MacOsKeychainMasterKeyStore.readOrCreate(account))

        val type = MacOsKeychainMasterKeyStore::class.java
        type.getDeclaredMethod("write", String::class.java, ByteArray::class.java).apply {
            isAccessible = true
            invoke(MacOsKeychainMasterKeyStore, account, ByteArray(32) { 12 })
        }
        assertContentEquals(ByteArray(32) { 12 }, MacOsKeychainMasterKeyStore.readOrCreate(account))
        val statusCheck = type.getDeclaredMethod("checkStatus", Int::class.java, String::class.java).apply {
            isAccessible = true
        }
        assertFails { statusCheck.invoke(MacOsKeychainMasterKeyStore, -1, "coverage") }
    }

    @Test
    fun macKeychain_concurrentReadOrCreate_toleratesDuplicate() {
        if (!System.getProperty("os.name").contains("Mac", ignoreCase = true)) return
        val account = "kryptostore-crypto-coverage-dup-${System.nanoTime()}"
        val barrier = java.util.concurrent.CyclicBarrier(2)
        val results = arrayOfNulls<ByteArray>(2)
        val errors = arrayOfNulls<Throwable>(2)
        val threads = (0..1).map { index ->
            Thread {
                try {
                    barrier.await()
                    results[index] = MacOsKeychainMasterKeyStore.readOrCreate(account)
                } catch (error: Throwable) {
                    errors[index] = error
                }
            }.also { it.start() }
        }
        threads.forEach { it.join() }
        assertTrue(errors.all { it == null }, "errors=${errors.toList()}")
        assertEquals(32, results[0]!!.size)
        assertEquals(32, results[1]!!.size)
        assertContentEquals(results[0], results[1])
    }

    @Test
    fun macKeychain_lookupBeforeWriteError_viaSecurityOverride() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            var findCalls = 0
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    findCalls++
                    // read() → NOT_FOUND so write() runs; write()'s find → other error (L60).
                    return if (findCalls == 1) {
                        MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                    } else {
                        -25291
                    }
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("override-lookup-error")
            }
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_duplicateAddStatus_isToleratedViaOverride() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        val stored = ByteArray(32) { 7 }
        try {
            var finds = 0
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    finds++
                    // 1: initial read miss, 2: write lookup miss, 3+: re-read winner's key
                    if (finds <= 2) return MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                    passwordLength.value = 32
                    val mem = com.sun.jna.Memory(32)
                    mem.write(0, stored, 0, 32)
                    passwordData.value = mem
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.ERR_SEC_DUPLICATE_ITEM

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            val key = MacOsKeychainMasterKeyStore.readOrCreate("override-duplicate")
            assertContentEquals(stored, key)
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun jvmStack_emptyExistingKeysetFile_recreates() = runTest {
        withTemporaryHome("empty-keyset") {
            val appId = "empty-keyset"
            val first = createJvmTinkStack(appId)
            first.postRotationInit()
            val keyset = resolve(".kryptostore/$appId/keyset.enc")
            assertTrue(keyset.exists() && keyset.length() > 0)
            keyset.writeBytes(ByteArray(0))
            assertTrue(keyset.exists() && keyset.length() == 0L)
            val recreated = createJvmTinkStack(appId)
            recreated.postRotationInit()
            val message = byteArrayOf(7, 7, 7)
            assertContentEquals(message, recreated.cipher.decrypt(recreated.cipher.encrypt(message)))
        }
    }

    @Test
    fun jvmStack_invalidRotationStamp_defaultsToZero() = runTest {
        withTemporaryHome("bad-rotation") {
            val appId = "bad-rotation"
            val stack = createJvmTinkStack(appId)
            stack.postRotationInit()
            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            rotation.writeText("not-a-number")
            // Elvis toLongOrNull() ?: 0L — treat as unset stamp, record now without rotating.
            assertFalse(stack.keyRotator.rotateKeyIfNeeded())
            assertTrue(rotation.readText().toLongOrNull() != null)
        }
    }

    @Test
    fun tinkAeadProvider_innerDoubleCheck_underContention() = runTest {
        com.google.crypto.tink.aead.AeadConfig.register()
        val handle = com.google.crypto.tink.KeysetHandle.generateNew(
            com.google.crypto.tink.aead.PredefinedAeadParameters.AES256_GCM,
        )
        repeat(50) {
            val provider = TinkAeadProvider(handle)
            val threads = (1..64).map {
                kotlin.concurrent.thread {
                    kotlinx.coroutines.runBlocking { provider.initialize() }
                }
            }
            threads.forEach { it.join() }
            provider.algorithm // must be initialized
            provider.replaceKeyset(handle.withRotatedAes256GcmPrimary())
            val threads2 = (1..64).map {
                kotlin.concurrent.thread {
                    kotlinx.coroutines.runBlocking { provider.initialize() }
                }
            }
            threads2.forEach { it.join() }
        }
    }

    @Test
    fun macKeychain_readAndUpdate_releaseItemRefViaOverride() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        val fakePtr = com.sun.jna.Pointer.createConstant(0xABC)
        try {
            var mode = "miss"
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = when (mode) {
                    "miss" -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND

                    "hit", "update" -> {
                        passwordLength.value = 32
                        // Allocate native memory for password bytes
                        val mem = com.sun.jna.Memory(32)
                        mem.write(0, ByteArray(32) { 9 }, 0, 32)
                        passwordData.value = mem
                        itemRef?.value = fakePtr
                        MacOsKeychainMasterKeyStore.NO_ERR
                    }

                    else -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    mode = "hit"
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }

            // First call: miss → add; second: hit with itemRef → cfRelease (L57)
            val first = MacOsKeychainMasterKeyStore.readOrCreate("override-itemref")
            assertEquals(32, first.size)
            val second = MacOsKeychainMasterKeyStore.readOrCreate("override-itemref")
            assertEquals(32, second.size)

            // Update path via reflective write with itemRef non-null (L64/L66)
            mode = "update"
            val type = MacOsKeychainMasterKeyStore::class.java
            type.getDeclaredMethod("write", String::class.java, ByteArray::class.java).apply {
                isAccessible = true
                invoke(MacOsKeychainMasterKeyStore, "override-itemref", ByteArray(32) { 3 })
            }
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_noErrWithNullItemRef_fallsThroughToAdd() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            var added = false
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    // NO_ERR but leave itemRef null → update condition fails, fall through to add
                    passwordLength.value = 0
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    added = true
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    error("should not update")

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            // Invoke write directly: find returns NO_ERR with null itemRef → skip update, add.
            MacOsKeychainMasterKeyStore::class.java
                .getDeclaredMethod("write", String::class.java, ByteArray::class.java)
                .apply { isAccessible = true }
                .invoke(MacOsKeychainMasterKeyStore, "null-itemref", ByteArray(32) { 1 })
            assertTrue(added)
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_readThrows_stillReleasesItemRef() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        val fakePtr = com.sun.jna.Pointer.createConstant(0xDEF)
        var released = false
        try {
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    // NO_ERR with itemRef set but null passwordData → IllegalStateException → finally releases
                    passwordLength.value = 32
                    passwordData.value = null
                    itemRef?.value = fakePtr
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) {
                    released = true
                }
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("throw-read")
            }
            assertTrue(released)
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_readThrows_withNullItemRef() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    passwordLength.value = 32
                    passwordData.value = null
                    // itemRef left null
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("throw-read-null-ref")
            }
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_rejectsWrongPasswordLength() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    passwordLength.value = 16
                    val mem = com.sun.jna.Memory(16)
                    mem.write(0, ByteArray(16) { 1 }, 0, 16)
                    passwordData.value = mem
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            assertFailsWith<IllegalArgumentException> {
                MacOsKeychainMasterKeyStore.readOrCreate("bad-length")
            }
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun macKeychain_unreadableAfterWrite_errors() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            var finds = 0
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    finds++
                    // Initial read + write lookup + post-write re-read all miss → unreadable error.
                    return MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("unreadable-after-write")
            }
            assertTrue(finds >= 3)
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }

    @Test
    fun posixStore_nonAtomicMoveFallback() = runTest {
        val previous = AtomicFileIo.forceNonAtomicMove
        AtomicFileIo.forceNonAtomicMove = true
        try {
            withTemporaryHome("posix-non-atomic") {
                val store = PosixSealedFileMasterKeyStore("coverage")
                val first = store.readOrCreate("master")
                assertEquals(32, first.size)
                assertContentEquals(first, store.readOrCreate("master"))
            }
        } finally {
            AtomicFileIo.forceNonAtomicMove = previous
        }
    }

    @Test
    fun jvmStack_nonAtomicMoveFallback() = runTest {
        val previous = AtomicFileIo.forceNonAtomicMove
        AtomicFileIo.forceNonAtomicMove = true
        try {
            withTemporaryHome("stack-non-atomic") {
                val stack = createJvmTinkStack("non-atomic")
                stack.postRotationInit()
                val message = "ok".encodeToByteArray()
                assertContentEquals(message, stack.cipher.decrypt(stack.cipher.encrypt(message)))
            }
        } finally {
            AtomicFileIo.forceNonAtomicMove = previous
        }
    }

    @Test
    fun macKeychain_successfulRead_withNullItemRef() {
        val previous = MacOsKeychainMasterKeyStore.securityOverride
        try {
            var mode = "miss"
            MacOsKeychainMasterKeyStore.securityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: com.sun.jna.ptr.IntByReference,
                    passwordData: com.sun.jna.ptr.PointerByReference,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int = when (mode) {
                    "miss" -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND

                    else -> {
                        passwordLength.value = 32
                        val mem = com.sun.jna.Memory(32)
                        mem.write(0, ByteArray(32) { 4 }, 0, 32)
                        passwordData.value = mem
                        // Intentionally leave itemRef null on successful read
                        MacOsKeychainMasterKeyStore.NO_ERR
                    }
                }

                override fun secKeychainAddGenericPassword(
                    keychain: com.sun.jna.Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: com.sun.jna.ptr.PointerByReference?,
                ): Int {
                    mode = "hit"
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(itemRef: com.sun.jna.Pointer?, attrList: com.sun.jna.Pointer?, length: Int, data: ByteArray): Int =
                    MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: com.sun.jna.Pointer?, data: com.sun.jna.Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: com.sun.jna.Pointer?) = error("should not cfRelease null-ref read")
            }
            val first = MacOsKeychainMasterKeyStore.readOrCreate("success-null-ref")
            assertEquals(32, first.size)
            val second = MacOsKeychainMasterKeyStore.readOrCreate("success-null-ref")
            assertEquals(32, second.size)
        } finally {
            MacOsKeychainMasterKeyStore.securityOverride = previous
        }
    }
}

private suspend inline fun withTemporaryHome(label: String, crossinline block: suspend java.io.File.() -> Unit) {
    val directory = Files.createTempDirectory("crypto-$label").toFile()
    val previous = System.getProperty("user.home")
    System.setProperty("user.home", directory.absolutePath)
    try {
        directory.block()
    } finally {
        if (previous == null) System.clearProperty("user.home") else System.setProperty("user.home", previous)
        directory.deleteRecursively()
    }
}

internal class JsonStringArrayCoverageTest {
    @Test
    fun parseJsonStringArray_rejectsNonStringElement() {
        org.junit.jupiter.api.assertThrows<IllegalArgumentException> { parseJsonStringArray("[123]") }
    }

    @Test
    fun parseJsonStringArray_rejectsUnquotedToken() {
        org.junit.jupiter.api.assertThrows<IllegalArgumentException> { parseJsonStringArray("[a]") }
    }

    @Test
    fun parseJsonStringArray_rejectsUnclosedQuote() {
        org.junit.jupiter.api.assertThrows<IllegalArgumentException> { parseJsonStringArray("""["x]""") }
    }
}
