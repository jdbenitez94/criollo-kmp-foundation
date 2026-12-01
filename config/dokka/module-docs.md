# Module criollo-kmp-foundation

Multiplatform building blocks under `dev.jdbenitez94.criollo`:

- **`:coroutines`** (`dev.jdbenitez94.criollo.coroutines`): keyed `TaskScope` execution
  (`SkipIfActive`, `ReplaceActive`, `Debounce`), plus `:coroutines:compose` and `:coroutines:viewmodel` adapters.
- **`:result`** (`dev.jdbenitez94.criollo.result`): `Outcome<out T>`, `Flow<T>.asOutcome()`, `kotlin.Result<T>.toOutcome()`, and progress-aware `Loadable<out T>`.
- **`:runtime`** (`dev.jdbenitez94.criollo.runtime`): `retryWithBackoff`, `RetryPolicy`, and `runCatchingCancellable`.
- **`:kryptostore`** (`dev.jdbenitez94.criollo.kryptostore*`): encrypted multiplatform storage (`kryptostore`, `crypto`, `serializers`, `preferences`, `android-delegates`, `migrate-android`).
- **`:ui`** (`dev.jdbenitez94.criollo.ui`): Compose Multiplatform UI utilities (`Color` CSS/ARGB
  helpers, `WindowSizeClassProvider`, `PlatformSystemBarStyle`, `SelectableTextScope`).
- **`:testing`** (`dev.jdbenitez94.criollo.testing`): `TestTags`, JUnit 5 meta-annotations, `MainTestDispatcherExtension`, and `KryptostorePackagingAssertions`.
