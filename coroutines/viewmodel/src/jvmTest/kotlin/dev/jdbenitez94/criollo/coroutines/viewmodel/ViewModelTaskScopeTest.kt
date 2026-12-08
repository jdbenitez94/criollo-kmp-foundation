package dev.jdbenitez94.criollo.coroutines.viewmodel

import androidx.lifecycle.ViewModel
import dev.jdbenitez94.criollo.coroutines.TaskScope
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isSameInstanceAs

private class TaskScopeViewModel : ViewModel() {
    val tasks by taskScope()
}

class ViewModelTaskScopeTest {

    @Nested
    inner class Delegate {

        @Test
        fun `when task scope then delegate caches scope`() {
            val viewModel = TaskScopeViewModel()
            val first: TaskScope = viewModel.tasks
            val second: TaskScope = viewModel.tasks
            expectThat(first).isSameInstanceAs(second)
        }
    }
}
