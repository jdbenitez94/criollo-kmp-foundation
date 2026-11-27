# KryptoStore

Multiplatform encrypted DataStore stack under `dev.jdbenitez94.criollo.kryptostore`:

- `:kryptostore:crypto` — Tink / Keystore / Keychain / WebCrypto
- `:kryptostore:serializers` — Envelope v1 + `StoreLocator` + `KryptostorePaths`
- `:kryptostore` — Encrypted & plain Proto DataStore
- `:kryptostore:preferences` — Encrypted & plain Preferences DataStore
- `:kryptostore:android` — Android `Context` delegates
- `:kryptostore:migrate-android` — Legacy store migration helpers

See [KryptoStore Architecture](../docs/architecture/kryptostore-architecture.md).
