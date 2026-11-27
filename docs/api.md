# API reference

HTML API docs are generated with [Dokka](https://github.com/Kotlin/dokka) from the published
library modules (`coroutines`, `coroutines-compose`, `coroutines-viewmodel`, `result`, `runtime`,
`testing`, `kryptostore`, `kryptostore-crypto`, `kryptostore-serializers`,
`kryptostore-preferences`, `kryptostore-android-delegates`, and `kryptostore-migrate-android`).

On GitHub Pages they are published next to this site at
[criollo-kmp-foundation.jdbenitez94.dev/api/](https://criollo-kmp-foundation.jdbenitez94.dev/api/).

Locally:

```bash
./gradlew dokkaGenerateHtml
```

Output: `build/dokka/html`.
