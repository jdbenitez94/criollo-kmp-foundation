# KryptoStore

Multiplatform encrypted DataStore stack under `dev.jdbenitez94.criollo.kryptostore`:

| Module                         | Role                                                                                |
| :----------------------------- | :---------------------------------------------------------------------------------- |
| `:kryptostore:crypto`          | Tink / Keystore / Keychain / WebCrypto, `CryptoRuntime`, rotation                   |
| `:kryptostore:serializers`     | Envelope v1 + `StoreLocator` + fail-closed corruption handling                      |
| `:kryptostore`                 | Encrypted & plain Proto DataStore (+ IndexedDB on web)                              |
| `:kryptostore:preferences`     | Encrypted & plain Preferences DataStore                                             |
| `:kryptostore:android`         | Android `Context` property delegates                                                |
| `:kryptostore:migrate-android` | `LegacyAeadMigration.decryptUnenveloped` (ESP and third-party stores are app-owned) |

## Start here

1. [Quick Start](../docs/guides/quick-start.md)
2. [KryptoStore Architecture](../docs/architecture/kryptostore-architecture.md)
3. [KryptoStore Crypto](../docs/features/kryptostore-crypto.md)
4. [KryptoStore Migration](../docs/features/kryptostore-migration.md) — what ships vs app-owned
5. [KryptoStore Spec](../docs/reference/kryptostore-spec.md)

Coverage gate: **100% LINE + BRANCH** Kover on published library modules.
