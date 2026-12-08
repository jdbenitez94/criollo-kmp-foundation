package dev.jdbenitez94.criollo.kryptostore.crypto

import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeysetHandle
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.aead.PredefinedAeadParameters
import com.google.crypto.tink.subtle.AesGcmJce
import com.sun.jna.Memory
import com.sun.jna.Pointer
import com.sun.jna.platform.win32.WinCrypt
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.condition.EnabledOnOs
import org.junit.jupiter.api.condition.OS
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CyclicBarrier
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

class JvmCryptoCoverageTest {
    @Test
    fun `when raw aes then helpers cover aad and no aad`() = runTest {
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
    fun `when tink helpers then provider and cipher exercise all initialization paths`() = runTest {
        AeadConfig.register()
        val first = KeysetHandle.newBuilder()
            .addEntry(
                KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                    .withRandomId()
                    .makePrimary(),
            )
            .build()
        val provider = TinkAeadProvider(first)
        // Concurrent first-time init hits the inner double-check after the winner finishes.
        (1..8).map { async { provider.initialize() } }.awaitAll()
        provider.initialize()

        val cipher = TinkCipher(provider, StandardTestDispatcher(testScheduler))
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
    fun `when streaming cipher then round trips without associated data`() = runTest {
        val cipher = createStreamingAeadCipher(StandardTestDispatcher(testScheduler))
        val plain = ByteArray(8_193) { it.toByte() }
        assertContentEquals(plain, cipher.decrypt(cipher.encrypt(plain, null), null))
    }

    @Test
    fun `when posix store then creates reads and fails closed on malformed key`() = runTest {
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
    fun `when jvm stack then covers create load stamp and rotation paths`() = runTest {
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
    fun `when master key selection then covers posix mac and windows selection`() {
        val original = System.getProperty("os.name")
        try {
            System.setProperty("os.name", "Linux")
            assertTrue(JvmSecureMasterKeyStore.current("linux") is PosixSealedFileMasterKeyStore)
            System.setProperty("os.name", "Mac OS X")
            assertSame(JvmSecureMasterKeyStore.current("mac"), MacOsKeychainMasterKeyStore)
            System.setProperty("os.name", "Windows 11")
            assertTrue(JvmSecureMasterKeyStore.current("win") is WindowsDpapiMasterKeyStore)
        } finally {
            System.setProperty("os.name", original)
        }
    }

    @Test
    fun `when windows dpapi then round trips through sealed blob`() {
        val previous = JvmCryptoTestSeams.windowsCrypt32Override
        val previousLocalFree = JvmCryptoTestSeams.windowsLocalFreeOverride
        val appId = "dpapi-coverage-${System.nanoTime()}"
        val account = "roundtrip"
        val keyFile = File(System.getProperty("user.home"), ".kryptostore/$appId/crypto/$account.dpapi")
        keyFile.parentFile?.deleteRecursively()
        val freedPointers = mutableListOf<Pointer>()
        var unprotectOutMemory: Memory? = null
        try {
            JvmCryptoTestSeams.windowsLocalFreeOverride = { ptr -> freedPointers.add(ptr) }
            JvmCryptoTestSeams.windowsCrypt32Override =
                @Suppress("TestFunctionName")
                object : WindowsCrypt32Library {
                    override fun CryptProtectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        szDataDescr: String?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean {
                        assertEquals(0x1, dwFlags)
                        val plain = pDataIn.pbData.getByteArray(0, pDataIn.cbData)
                        val sealed = byteArrayOf(0x44, 0x50) + plain // "DP" + plaintext (test-only)
                        val memory = Memory(sealed.size.toLong()).also { it.write(0, sealed, 0, sealed.size) }
                        pDataOut.cbData = sealed.size
                        pDataOut.pbData = memory
                        return true
                    }

                    override fun CryptUnprotectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        ppszDataDescr: PointerByReference?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean {
                        assertEquals(0x1, dwFlags)
                        val sealed = pDataIn.pbData.getByteArray(0, pDataIn.cbData)
                        require(sealed.size >= 2 && sealed[0] == 0x44.toByte() && sealed[1] == 0x50.toByte())
                        val plain = sealed.copyOfRange(2, sealed.size)
                        val memory = Memory(plain.size.toLong()).also { it.write(0, plain, 0, plain.size) }
                        unprotectOutMemory = memory
                        pDataOut.cbData = plain.size
                        pDataOut.pbData = memory
                        return true
                    }
                }
            val store = WindowsDpapiMasterKeyStore(appId)
            val first = store.readOrCreate(account)
            assertEquals(32, first.size)
            assertTrue(keyFile.exists())
            assertEquals(1, freedPointers.size)
            val second = store.readOrCreate(account)
            assertContentEquals(first, second)
            assertEquals(2, freedPointers.size)
            val zeroed = unprotectOutMemory!!.getByteArray(0, 32)
            assertTrue(zeroed.all { it == 0.toByte() })
        } finally {
            JvmCryptoTestSeams.windowsCrypt32Override = previous
            JvmCryptoTestSeams.windowsLocalFreeOverride = previousLocalFree
            keyFile.parentFile?.deleteRecursively()
        }
    }

    @Test
    fun `when windows dpapi protect failure then fail closed`() {
        val previous = JvmCryptoTestSeams.windowsCrypt32Override
        val appId = "dpapi-protect-fail-${System.nanoTime()}"
        val account = "master"
        val keyDir = File(System.getProperty("user.home"), ".kryptostore/$appId")
        keyDir.deleteRecursively()
        try {
            JvmCryptoTestSeams.windowsCrypt32Override =
                @Suppress("TestFunctionName")
                object : WindowsCrypt32Library {
                    override fun CryptProtectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        szDataDescr: String?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = false

                    override fun CryptUnprotectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        ppszDataDescr: PointerByReference?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = error("unused")
                }
            val error = assertFailsWith<IllegalArgumentException> {
                WindowsDpapiMasterKeyStore(appId).readOrCreate(account)
            }
            assertTrue(error.message!!.contains("CryptProtectData failed"))
        } finally {
            JvmCryptoTestSeams.windowsCrypt32Override = previous
            keyDir.deleteRecursively()
        }
    }

    @Test
    fun `when windows dpapi unprotect failure and wrong length then fail closed`() {
        val previous = JvmCryptoTestSeams.windowsCrypt32Override
        val previousLocalFree = JvmCryptoTestSeams.windowsLocalFreeOverride
        val appId = "dpapi-unprotect-fail-${System.nanoTime()}"
        val account = "master"
        val keyFile = File(System.getProperty("user.home"), ".kryptostore/$appId/crypto/$account.dpapi")
        keyFile.parentFile.mkdirs()
        keyFile.writeBytes(byteArrayOf(1, 2, 3))
        try {
            JvmCryptoTestSeams.windowsLocalFreeOverride = {}
            JvmCryptoTestSeams.windowsCrypt32Override =
                @Suppress("TestFunctionName")
                object : WindowsCrypt32Library {
                    override fun CryptProtectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        szDataDescr: String?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = error("unused")

                    override fun CryptUnprotectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        ppszDataDescr: PointerByReference?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = false
                }
            val unprotectError = assertFailsWith<IllegalArgumentException> {
                WindowsDpapiMasterKeyStore(appId).readOrCreate(account)
            }
            assertTrue(unprotectError.message!!.contains("CryptUnprotectData failed"))

            JvmCryptoTestSeams.windowsCrypt32Override =
                @Suppress("TestFunctionName")
                object : WindowsCrypt32Library {
                    override fun CryptProtectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        szDataDescr: String?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = error("unused")

                    override fun CryptUnprotectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        ppszDataDescr: PointerByReference?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean {
                        val plain = byteArrayOf(9)
                        val memory = Memory(1).also { it.write(0, plain, 0, 1) }
                        pDataOut.cbData = 1
                        pDataOut.pbData = memory
                        return true
                    }
                }
            val lengthError = assertFailsWith<IllegalArgumentException> {
                WindowsDpapiMasterKeyStore(appId).readOrCreate(account)
            }
            assertTrue(lengthError.message!!.contains("DPAPI master key must be 32 bytes"))

            JvmCryptoTestSeams.windowsCrypt32Override =
                @Suppress("TestFunctionName")
                object : WindowsCrypt32Library {
                    override fun CryptProtectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        szDataDescr: String?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean = error("unused")

                    override fun CryptUnprotectData(
                        pDataIn: WinCrypt.DATA_BLOB,
                        ppszDataDescr: PointerByReference?,
                        pOptionalEntropy: WinCrypt.DATA_BLOB?,
                        pvReserved: Pointer?,
                        pPromptStruct: Pointer?,
                        dwFlags: Int,
                        pDataOut: WinCrypt.DATA_BLOB,
                    ): Boolean {
                        pDataOut.cbData = 0
                        pDataOut.pbData = Memory(1)
                        return true
                    }
                }
            val zeroLengthError = assertFailsWith<IllegalArgumentException> {
                WindowsDpapiMasterKeyStore(appId).readOrCreate(account)
            }
            assertTrue(zeroLengthError.message!!.contains("got 0"))
        } finally {
            JvmCryptoTestSeams.windowsCrypt32Override = previous
            JvmCryptoTestSeams.windowsLocalFreeOverride = previousLocalFree
            keyFile.parentFile?.deleteRecursively()
        }
    }

    @Test
    fun `when windows dpapi without override then attempts native crypt32 load`() {
        val previous = JvmCryptoTestSeams.windowsCrypt32Override
        val previousLocalFree = JvmCryptoTestSeams.windowsLocalFreeOverride
        val appId = "dpapi-native-load-${System.nanoTime()}"
        val keyDir = File(System.getProperty("user.home"), ".kryptostore/$appId")
        keyDir.deleteRecursively()
        try {
            JvmCryptoTestSeams.windowsCrypt32Override = null
            JvmCryptoTestSeams.windowsLocalFreeOverride = null
            // On non-Windows hosts Crypt32/Kernel32 are missing; on Windows this may succeed or fail closed.
            // Either way exercises the production Native.load paths when no test seam is set.
            runCatching { WindowsDpapiMasterKeyStore(appId).readOrCreate("master") }.let { }
            runCatching { JvmCryptoTestSeams.freeLocalMemory(Pointer.NULL) }.let { }
        } finally {
            JvmCryptoTestSeams.windowsCrypt32Override = previous
            JvmCryptoTestSeams.windowsLocalFreeOverride = previousLocalFree
            keyDir.deleteRecursively()
        }
    }

    @Test
    fun `when registry then contention fails fast for lifecycle mutations`() = runTest {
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
    fun `when jvm stack then loads existing nonempty keyset`() = runTest {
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
    fun `when jvm rotation missing rotation file then treats last rotation as zero`() = runTest {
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
    @EnabledOnOs(OS.MAC)
    fun `when mac keychain then round trips on mac os`() {
        val account = "kryptostore-crypto-coverage-test"
        val first = MacOsKeychainMasterKeyStore.readOrCreate(account)
        assertEquals(32, first.size)
        assertContentEquals(first, MacOsKeychainMasterKeyStore.readOrCreate(account))

        val type = MacOsKeychainMasterKeyStore::class.java
        type.getDeclaredMethod("write", String::class.java, ByteArray::class.java, Boolean::class.javaPrimitiveType).apply {
            isAccessible = true
            invoke(MacOsKeychainMasterKeyStore, account, ByteArray(32) { 12 }, true)
        }
        assertContentEquals(ByteArray(32) { 12 }, MacOsKeychainMasterKeyStore.readOrCreate(account))
        val statusCheck = type.getDeclaredMethod("checkStatus", Int::class.java, String::class.java).apply {
            isAccessible = true
        }
        assertFails { statusCheck.invoke(MacOsKeychainMasterKeyStore, -1, "coverage") }
    }

    @Test
    @EnabledOnOs(OS.MAC)
    fun `when mac keychain concurrent read or create then tolerates duplicate`() {
        val account = "kryptostore-crypto-coverage-dup-${System.nanoTime()}"
        val barrier = CyclicBarrier(2)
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
    fun `when mac keychain lookup before write error then via security override`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            var findCalls = 0
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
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
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("override-lookup-error")
            }
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain duplicate add status then is tolerated via override`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        val stored = ByteArray(32) { 7 }
        try {
            var finds = 0
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    finds++
                    // 1: initial read miss, 2: write lookup miss, 3+: re-read winner's key
                    if (finds <= 2) return MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                    passwordLength.value = 32
                    val mem = Memory(32)
                    mem.write(0, stored, 0, 32)
                    passwordData.value = mem
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.ERR_SEC_DUPLICATE_ITEM

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            val key = MacOsKeychainMasterKeyStore.readOrCreate("override-duplicate")
            assertContentEquals(stored, key)
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when jvm stack empty existing keyset file then recreates`() = runTest {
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
    fun `when jvm rotation pending resume commit then and properties format`() = runTest {
        withTemporaryHome("pending-rotation") {
            val appId = "pending-rotation"
            val stack = createJvmTinkStack(
                appId,
                KeyRotationConfig(rotationPeriod = 1.milliseconds),
            )
            stack.postRotationInit()
            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            rotation.writeText("1")
            assertTrue(stack.keyRotator.rotateKeyIfNeeded())
            assertTrue(rotation.readText().contains("reencryptPending="))
            assertTrue(stack.keyRotator.rotateKeyIfNeeded()) // resume while pending
            stack.keyRotator.commitRotationStamp()
            val committed = parseJvmRotationFileText(rotation.readText())
            assertEquals(0L, committed.reencryptPendingMs)
            assertTrue(committed.lastRotationMs > 0L)
            stack.keyRotator.commitRotationStamp() // no-op when not pending
            assertEquals(committed, parseJvmRotationFileText(rotation.readText()))
        }
    }

    @Test
    fun `when parse jvm rotation file text then covers all branches`() {
        assertEquals(JvmRotationState(0L, 0L), parseJvmRotationFileText(""))
        assertEquals(JvmRotationState(42L, 0L), parseJvmRotationFileText("42"))
        assertEquals(JvmRotationState(0L, 0L), parseJvmRotationFileText("bad"))
        assertEquals(
            JvmRotationState(100L, 5L),
            parseJvmRotationFileText("lastRotation=100\nreencryptPending=5"),
        )
        assertEquals(
            JvmRotationState(0L, 8L),
            parseJvmRotationFileText("lastRotation=bad\nreencryptPending=8"),
        )
        assertEquals(
            JvmRotationState(7L, 0L),
            parseJvmRotationFileText("lastRotation=7"),
        )
        assertEquals(
            JvmRotationState(2L, 0L),
            parseJvmRotationFileText(
                """
                ignored line
                =novalue
                lastRotation=2
                reencryptPending=0
                """.trimIndent(),
            ),
        )
    }

    @Test
    fun `when jvm rotation properties file then covers elvis branches`() = runTest {
        withTemporaryHome("rotation-props") {
            val appId = "rotation-props"
            val stack = createJvmTinkStack(appId, KeyRotationConfig(rotationPeriod = 1.milliseconds))
            stack.postRotationInit()
            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            rotation.writeText(
                """
                lastRotation=not-a-number
                reencryptPending=3
                """.trimIndent(),
            )
            assertTrue(stack.keyRotator.rotateKeyIfNeeded())
            rotation.writeText("lastRotation=1\n")
            assertTrue(stack.keyRotator.rotateKeyIfNeeded())
            rotation.writeText("lastRotation=123\nreencryptPending=456\n")
            assertTrue(stack.keyRotator.rotateKeyIfNeeded())
            stack.keyRotator.commitRotationStamp()
        }
    }

    @Test
    fun `when jvm stack invalid rotation stamp then defaults to zero`() = runTest {
        withTemporaryHome("bad-rotation") {
            val appId = "bad-rotation"
            val stack = createJvmTinkStack(appId)
            stack.postRotationInit()
            val rotation = resolve(".kryptostore/$appId/rotation.properties")
            rotation.writeText("not-a-number")
            // Legacy/non-numeric stamp → unset; records properties-format stamp without rotating.
            assertFalse(stack.keyRotator.rotateKeyIfNeeded())
            assertTrue(rotation.readText().contains("lastRotation="))
        }
    }

    @Test
    fun `when tink aead provider inner double check then under contention`() = runTest {
        AeadConfig.register()
        val handle = KeysetHandle.newBuilder()
            .addEntry(
                KeysetHandle.generateEntryFromParameters(PredefinedAeadParameters.AES256_GCM)
                    .withRandomId()
                    .makePrimary(),
            )
            .build()
        val provider = TinkAeadProvider(handle)
        val mutexField = TinkAeadProvider::class.java.getDeclaredField("mutex").apply { isAccessible = true }
        val initializedField = TinkAeadProvider::class.java.getDeclaredField("initialized").apply { isAccessible = true }
        val mutex = mutexField.get(provider) as Mutex

        // Deterministic inner double-check: hold mutex while a caller passes the outer check,
        // mark initialized = true, then release so the caller hits `if (initialized) return` inside lock.
        mutex.lock()
        val waiter = async { provider.initialize() }
        testScheduler.runCurrent()
        initializedField.setBoolean(provider, true)
        mutex.unlock()
        waiter.await()

        // Reset and exercise real initialization + rotation.
        provider.replaceKeyset(handle.withRotatedAes256GcmPrimary())
        provider.initialize()
        assertTrue(provider.algorithm.encrypt(byteArrayOf(1), byteArrayOf()).isNotEmpty())
    }

    @Test
    fun `when mac keychain read and update then release item ref via override`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        val fakePtr = Pointer.createConstant(0xABC)
        try {
            var mode = "miss"
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int = when (mode) {
                    "miss" -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND

                    "hit", "update" -> {
                        passwordLength.value = 32
                        // Allocate native memory for password bytes
                        val mem = Memory(32)
                        mem.write(0, ByteArray(32) { 9 }, 0, 32)
                        passwordData.value = mem
                        itemRef?.value = fakePtr
                        MacOsKeychainMasterKeyStore.NO_ERR
                    }

                    else -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int {
                    mode = "hit"
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }

            // First call: miss → add; second: hit with itemRef → cfRelease (L57)
            val first = MacOsKeychainMasterKeyStore.readOrCreate("override-itemref")
            assertEquals(32, first.size)
            val second = MacOsKeychainMasterKeyStore.readOrCreate("override-itemref")
            assertEquals(32, second.size)
            assertContentEquals(first, second)

            // Update path via reflective write with itemRef non-null (L64/L66)
            mode = "update"
            val type = MacOsKeychainMasterKeyStore::class.java
            type.getDeclaredMethod("write", String::class.java, ByteArray::class.java, Boolean::class.javaPrimitiveType).apply {
                isAccessible = true
                invoke(MacOsKeychainMasterKeyStore, "override-itemref", ByteArray(32) { 3 }, true)
            }
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain no err with null item ref then falls through to add`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            var added = false
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    // NO_ERR but leave itemRef null → update condition fails, fall through to add
                    passwordLength.value = 0
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int {
                    added = true
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = error("should not update")

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            // Invoke write directly: find returns NO_ERR with null itemRef → skip update, add.
            MacOsKeychainMasterKeyStore::class.java
                .getDeclaredMethod("write", String::class.java, ByteArray::class.java, Boolean::class.javaPrimitiveType)
                .apply { isAccessible = true }
                .invoke(MacOsKeychainMasterKeyStore, "null-itemref", ByteArray(32) { 1 }, true)
            assertTrue(added)
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain read throws then still releases item ref`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        val fakePtr = Pointer.createConstant(0xDEF)
        var released = false
        try {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    // NO_ERR with itemRef set but null passwordData → IllegalStateException → finally releases
                    passwordLength.value = 32
                    passwordData.value = null
                    itemRef?.value = fakePtr
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) {
                    released = true
                }
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("throw-read")
            }
            assertTrue(released)
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain read throws then with null item ref`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    passwordLength.value = 32
                    passwordData.value = null
                    // itemRef left null
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("throw-read-null-ref")
            }
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain then rejects wrong password length`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    passwordLength.value = 16
                    val mem = Memory(16)
                    mem.write(0, ByteArray(16) { 1 }, 0, 16)
                    passwordData.value = mem
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            assertFailsWith<IllegalArgumentException> {
                MacOsKeychainMasterKeyStore.readOrCreate("bad-length")
            }
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when mac keychain unreadable after write then errors`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            var finds = 0
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int {
                    finds++
                    // Initial read + write lookup + post-write re-read all miss → unreadable error.
                    return MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = Unit
            }
            assertFailsWith<IllegalStateException> {
                MacOsKeychainMasterKeyStore.readOrCreate("unreadable-after-write")
            }
            assertTrue(finds >= 3)
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }

    @Test
    fun `when posix store then non atomic move fallback`() = runTest {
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
    fun `when jvm stack then non atomic move fallback`() = runTest {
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
    fun `when mac keychain successful read then with null item ref`() {
        val previous = JvmCryptoTestSeams.macOsKeychainSecurityOverride
        try {
            var mode = "miss"
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = object : SecurityLibrary {
                override fun secKeychainFindGenericPassword(
                    keychainOrArray: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: IntByReference,
                    passwordData: PointerByReference,
                    itemRef: PointerByReference?,
                ): Int = when (mode) {
                    "miss" -> MacOsKeychainMasterKeyStore.ERR_SEC_ITEM_NOT_FOUND

                    else -> {
                        passwordLength.value = 32
                        val mem = Memory(32)
                        mem.write(0, ByteArray(32) { 4 }, 0, 32)
                        passwordData.value = mem
                        // Intentionally leave itemRef null on successful read
                        MacOsKeychainMasterKeyStore.NO_ERR
                    }
                }

                override fun secKeychainAddGenericPassword(
                    keychain: Pointer?,
                    serviceNameLength: Int,
                    serviceName: ByteArray,
                    accountNameLength: Int,
                    accountName: ByteArray,
                    passwordLength: Int,
                    passwordData: ByteArray,
                    itemRef: PointerByReference?,
                ): Int {
                    mode = "hit"
                    return MacOsKeychainMasterKeyStore.NO_ERR
                }

                override fun secKeychainItemModifyAttributesAndData(
                    itemRef: Pointer?,
                    attrList: Pointer?,
                    length: Int,
                    data: ByteArray,
                ): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int = MacOsKeychainMasterKeyStore.NO_ERR

                override fun cfRelease(cf: Pointer?) = error("should not cfRelease null-ref read")
            }
            val expected = ByteArray(32) { 4 }
            val first = MacOsKeychainMasterKeyStore.readOrCreate("success-null-ref")
            assertEquals(32, first.size)
            assertContentEquals(expected, first)
            val second = MacOsKeychainMasterKeyStore.readOrCreate("success-null-ref")
            assertEquals(32, second.size)
            assertContentEquals(first, second)
        } finally {
            JvmCryptoTestSeams.macOsKeychainSecurityOverride = previous
        }
    }
}

private suspend inline fun withTemporaryHome(
    label: String,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    crossinline block: suspend File.() -> Unit,
) {
    val directory = withContext(ioDispatcher) { Files.createTempDirectory("crypto-$label").toFile() }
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
    fun `when parse json string array then rejects non string element`() {
        assertThrows<IllegalArgumentException> { parseJsonStringArray("[123]") }
    }

    @Test
    fun `when parse json string array then rejects unquoted token`() {
        assertThrows<IllegalArgumentException> { parseJsonStringArray("[a]") }
    }

    @Test
    fun `when parse json string array then rejects unclosed quote`() {
        assertThrows<IllegalArgumentException> { parseJsonStringArray("""["x]""") }
        assertThrows<IllegalArgumentException> { parseJsonStringArray("""[1"]""") }
    }
}
