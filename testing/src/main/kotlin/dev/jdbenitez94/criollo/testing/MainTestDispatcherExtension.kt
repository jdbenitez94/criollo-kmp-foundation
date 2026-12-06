package dev.jdbenitez94.criollo.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.extension.AfterEachCallback
import org.junit.jupiter.api.extension.BeforeEachCallback
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.api.extension.ExtensionContext

/**
 * Installs [Dispatchers.Main] with a [TestDispatcher] for each test method.
 *
 * Use with `@ExtendWith(MainTestDispatcherExtension::class)` or [@MainTestDispatcher].
 * Access the active dispatcher via [dispatcher] when the extension is registered as a field:
 *
 * ```kotlin
 * @ExtendWith(MainTestDispatcherExtension::class)
 * class MyViewModelTest {
 *     @RegisterExtension
 *     @JvmField
 *     val main = MainTestDispatcherExtension()
 *
 *     @Test
 *     fun loads() = runTest(main.dispatcher) { … }
 * }
 * ```
 */
@OptIn(ExperimentalCoroutinesApi::class)
public class MainTestDispatcherExtension(private val dispatcherFactory: () -> TestDispatcher = { StandardTestDispatcher() }) :
    BeforeEachCallback,
    AfterEachCallback {

    private var _dispatcher: TestDispatcher? = null

    /** Active [TestDispatcher] installed as [Dispatchers.Main] for the current test. */
    public val dispatcher: TestDispatcher
        get() = _dispatcher
            ?: throw UninitializedPropertyAccessException("lateinit property dispatcher has not been initialized")

    public override fun beforeEach(context: ExtensionContext) {
        val created = dispatcherFactory()
        _dispatcher = created
        Dispatchers.setMain(created)
    }

    public override fun afterEach(context: ExtensionContext) {
        Dispatchers.resetMain()
    }
}

/** Marks a test class to install [Dispatchers.Main] via [MainTestDispatcherExtension]. */
@ExtendWith(MainTestDispatcherExtension::class)
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS)
public annotation class MainTestDispatcher
