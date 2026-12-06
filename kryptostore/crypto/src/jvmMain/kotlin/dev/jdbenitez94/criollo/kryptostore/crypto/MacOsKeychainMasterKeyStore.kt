package dev.jdbenitez94.criollo.kryptostore.crypto

import com.sun.jna.FunctionMapper
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.NativeLibrary
import com.sun.jna.Pointer
import com.sun.jna.ptr.IntByReference
import com.sun.jna.ptr.PointerByReference
import java.lang.reflect.Method
import java.security.SecureRandom

internal object MacOsKeychainMasterKeyStore : JvmSecureMasterKeyStore {
    internal const val NO_ERR = 0
    internal const val ERR_SEC_ITEM_NOT_FOUND = -25300
    internal const val ERR_SEC_DUPLICATE_ITEM = -25299
    private const val SERVICE = "dev.jdbenitez94.criollo.kryptostore"
    private const val MASTER_KEY_BYTES = 32

    // Lazy: referencing this object from JvmSecureMasterKeyStore.current() must not load
    // Security.framework on non-macOS JVMs (Linux CI).
    private val defaultSecurity by lazy {
        Native.load(
            "Security",
            SecurityLibrary::class.java,
            mapOf(Library.OPTION_FUNCTION_MAPPER to SecurityFunctionMapper),
        )
    }

    private val security: SecurityLibrary
        get() = JvmCryptoTestSeams.macOsKeychainSecurityOverride ?: defaultSecurity

    public override fun readOrCreate(account: String): ByteArray {
        read(account)?.let { return it }
        val generated = ByteArray(MASTER_KEY_BYTES).also { SecureRandom().nextBytes(it) }
        // Create-only: never overwrite a winner's key if another thread/process raced us.
        write(account, generated, overwriteIfExists = false)
        // Another thread/process may have won the create race (DUPLICATE); always trust Keychain.
        return read(account)
            ?: error("macOS Keychain write completed but master key for account=$account is unreadable")
    }

    private fun read(account: String): ByteArray? {
        val passwordLength = IntByReference()
        val passwordData = PointerByReference()
        val itemRef = PointerByReference()
        val status = find(account, passwordLength, passwordData, itemRef)
        if (status == ERR_SEC_ITEM_NOT_FOUND) return null
        checkStatus(status, "read")
        val ref = itemRef.value
        return try {
            val length = passwordLength.value
            require(length == MASTER_KEY_BYTES) {
                "macOS Keychain master key must be $MASTER_KEY_BYTES bytes, got $length"
            }
            val pointer = passwordData.value
                ?: error("macOS Keychain read returned null password data")
            pointer.getByteArray(0, MASTER_KEY_BYTES)
        } finally {
            security.secKeychainItemFreeContent(null, passwordData.value)
            if (ref != null) {
                security.cfRelease(ref)
            }
        }
    }

    /** Explicit overwrite path (also targeted by reflective coverage tests). */
    private fun write(account: String, value: ByteArray) {
        write(account, value, overwriteIfExists = true)
    }

    private fun write(
        account: String,
        value: ByteArray,
        overwriteIfExists: Boolean,
    ) {
        val itemRef = PointerByReference()
        val findStatus = find(account, IntByReference(), PointerByReference(), itemRef)
        val existing = itemRef.value
        if (findStatus == NO_ERR && existing != null) {
            if (!overwriteIfExists) {
                security.cfRelease(existing)
                return
            }
            val updateStatus = security.secKeychainItemModifyAttributesAndData(existing, null, value.size, value)
            security.cfRelease(existing)
            checkStatus(updateStatus, "update")
            return
        }
        if (findStatus != ERR_SEC_ITEM_NOT_FOUND) checkStatus(findStatus, "lookup-before-write")
        val service = SERVICE.encodeToByteArray()
        val accountBytes = account.encodeToByteArray()
        val status = security.secKeychainAddGenericPassword(
            null,
            service.size,
            service,
            accountBytes.size,
            accountBytes,
            value.size,
            value,
            null,
        )
        if (status != ERR_SEC_DUPLICATE_ITEM) checkStatus(status, "add")
    }

    private fun find(
        account: String,
        passwordLength: IntByReference,
        passwordData: PointerByReference,
        itemRef: PointerByReference,
    ): Int {
        val service = SERVICE.encodeToByteArray()
        val accountBytes = account.encodeToByteArray()
        return security.secKeychainFindGenericPassword(
            null,
            service.size,
            service,
            accountBytes.size,
            accountBytes,
            passwordLength,
            passwordData,
            itemRef,
        )
    }

    private fun checkStatus(status: Int, operation: String) {
        if (status != NO_ERR) {
            throw IllegalStateException("macOS Keychain $operation failed with OSStatus=$status")
        }
    }
}

private object SecurityFunctionMapper : FunctionMapper {
    private val names = mapOf(
        "secKeychainFindGenericPassword" to "SecKeychainFindGenericPassword",
        "secKeychainAddGenericPassword" to "SecKeychainAddGenericPassword",
        "secKeychainItemModifyAttributesAndData" to "SecKeychainItemModifyAttributesAndData",
        "secKeychainItemFreeContent" to "SecKeychainItemFreeContent",
        "cfRelease" to "CFRelease",
    )

    public override fun getFunctionName(library: NativeLibrary, method: Method): String = names.getValue(method.name)
}

/** JNA bridge to macOS Security.framework — package-visible for test fakes. */
internal interface SecurityLibrary : Library {
    public fun secKeychainFindGenericPassword(
        keychainOrArray: Pointer?,
        serviceNameLength: Int,
        serviceName: ByteArray,
        accountNameLength: Int,
        accountName: ByteArray,
        passwordLength: IntByReference,
        passwordData: PointerByReference,
        itemRef: PointerByReference?,
    ): Int

    public fun secKeychainAddGenericPassword(
        keychain: Pointer?,
        serviceNameLength: Int,
        serviceName: ByteArray,
        accountNameLength: Int,
        accountName: ByteArray,
        passwordLength: Int,
        passwordData: ByteArray,
        itemRef: PointerByReference?,
    ): Int

    public fun secKeychainItemModifyAttributesAndData(
        itemRef: Pointer?,
        attrList: Pointer?,
        length: Int,
        data: ByteArray,
    ): Int

    public fun secKeychainItemFreeContent(attrList: Pointer?, data: Pointer?): Int

    public fun cfRelease(cf: Pointer?)
}
