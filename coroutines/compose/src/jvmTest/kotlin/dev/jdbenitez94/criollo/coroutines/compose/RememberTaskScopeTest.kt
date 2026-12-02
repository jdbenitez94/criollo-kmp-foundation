package dev.jdbenitez94.criollo.coroutines.compose

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.jdbenitez94.criollo.coroutines.TaskKey
import dev.jdbenitez94.criollo.coroutines.TaskPolicy
import dev.jdbenitez94.criollo.coroutines.TaskScope
import kotlinx.coroutines.delay
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isFalse
import strikt.assertions.isNotNull
import strikt.assertions.isTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class RememberTaskScopeTest {

    @Test
    fun rememberTaskScope_returnsScope() = runComposeUiTest {
        var scope: TaskScope? = null
        setContent {
            scope = rememberTaskScope()
        }
        waitForIdle()
        expectThat(scope).isNotNull()
    }

    @Test
    fun rememberTaskScope_cancelsTasksOnDispose() = runComposeUiTest {
        val visibility = mutableStateOf(true)
        val key = TaskKey.of("compose.dispose")
        var scopeHolder: TaskScope? = null

        setContent {
            if (visibility.value) {
                val tasks = rememberTaskScope()
                scopeHolder = tasks
                LaunchedEffect(tasks) {
                    tasks.launch(key, TaskPolicy.SkipIfActive) {
                        delay(60.seconds)
                    }
                }
            }
        }
        waitForIdle()
        val scope = scopeHolder
        expectThat(scope).isNotNull()
        expectThat(scope!!.isActive(key)).isTrue()

        visibility.value = false
        waitForIdle()
        expectThat(scope.isActive(key)).isFalse()
    }
}
