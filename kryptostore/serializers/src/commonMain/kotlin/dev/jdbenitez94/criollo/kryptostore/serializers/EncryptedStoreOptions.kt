package dev.jdbenitez94.criollo.kryptostore.serializers

/**
 * Options for encrypted DataStore serializers (`EncryptedProtoSerializer` and `EncryptedPreferencesSerializer`).
 *
 * - Associated data (AAD) defaults to `deriveStoreAssociatedData(storeName, schemaVersion)`
 *   (`"$storeName|v$schemaVersion"`) unless [associatedData] is explicitly provided.
 * - [legacyAssociatedData] enables transparent fallback decryption when migrating AAD bindings.
 * - [allowPlaintextRead] defaults to **false** (fail-closed). Opt in only for one-way plaintext migration reads.
 *
 * Live serializers snapshot these values at construction; mutating this instance afterward
 * does not affect an already-built serializer.
 */
public class EncryptedStoreOptions {
    /** Logical store identifier used to derive default AEAD associated data. */
    public var storeName: String = "default"

    /** Schema version number bound into default AEAD associated data. */
    public var schemaVersion: Int = 1

    /** Explicit AEAD associated data override; when `null`, derived from [storeName] and [schemaVersion]. */
    public var associatedData: ByteArray? = null

    /** Optional previous AEAD associated data tried as a fallback during decryption. */
    public var legacyAssociatedData: ByteArray? = null

    /** Whether unencrypted payloads without `SVBLENC1` magic may be read during migration (defaults to `false`). */
    public var allowPlaintextRead: Boolean = false

    /** Returns [associatedData] if set, or [deriveStoreAssociatedData] for [storeName] and [schemaVersion]. */
    public fun resolvedAssociatedData(): ByteArray = associatedData ?: deriveStoreAssociatedData(storeName, schemaVersion)

    /** When [storeName] is still the class default (`"default"`), adopts [name] (from [StoreLocator]). */
    public fun applyDefaultStoreName(name: String) {
        if (storeName == "default") {
            storeName = name
        }
    }
}

/** Derives canonical UTF-8 AEAD associated data (`"$storeName|v$schemaVersion"`). */
public fun deriveStoreAssociatedData(storeName: String, schemaVersion: Int): ByteArray = "$storeName|v$schemaVersion".encodeToByteArray()

/** Builder DSL for [EncryptedStoreOptions]. */
public fun EncryptedStoreOptions(block: EncryptedStoreOptions.() -> Unit): EncryptedStoreOptions = EncryptedStoreOptions().apply(block)
