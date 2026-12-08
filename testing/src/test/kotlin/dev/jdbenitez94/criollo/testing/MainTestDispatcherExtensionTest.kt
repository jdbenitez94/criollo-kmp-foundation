package dev.jdbenitez94.criollo.testing

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.RegisterExtension
import strikt.api.expectCatching
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isSuccess

@OptIn(ExperimentalCoroutinesApi::class)
class MainTestDispatcherExtensionTest {

    @Nested
    @MainTestDispatcher
    inner class AnnotationInstallsMain {

        @Test
        fun `when main then is available`() {
            expectCatching { Dispatchers.Main.toString() }.isSuccess()
        }
    }

    @Nested
    inner class RegisterExtensionExposesDispatcher {

        @RegisterExtension
        @JvmField
        val main = MainTestDispatcherExtension { UnconfinedTestDispatcher() }

        @Test
        fun `when dispatcher then is exposed and main installed`() {
            // Touch the lateinit property after BeforeEachCallback ran.
            expectThat(main.dispatcher.toString()).isEqualTo(main.dispatcher.toString())
            expectCatching { Dispatchers.Main.toString() }.isSuccess()
        }

        @Test
        fun `when dispatcher then throws before before each`() {
            val uninitialized = MainTestDispatcherExtension()
            org.junit.jupiter.api.assertThrows<UninitializedPropertyAccessException> {
                uninitialized.dispatcher
            }
        }
    }
}
