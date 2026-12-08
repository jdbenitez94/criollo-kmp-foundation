package dev.jdbenitez94.criollo.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.jupiter.api.Test
import strikt.api.expectThat
import strikt.assertions.isEqualTo
import strikt.assertions.isNotNull
import strikt.assertions.isSameInstanceAs

class UiPrimitivesTest {
    @Test
    fun `when window size class provider provides local window width size class then passes`() = runComposeUiTest {
        var observedDefault: WindowWidthSizeClass? = null
        var observedProvided: WindowWidthSizeClass? = null

        setContent {
            observedDefault = LocalWindowWidthSizeClass.current
            WindowSizeClassProvider {
                observedProvided = LocalWindowWidthSizeClass.current
            }
        }
        waitForIdle()

        expectThat(observedDefault).isEqualTo(WindowWidthSizeClass.Compact)
        expectThat(observedProvided).isNotNull()
    }

    @Test
    fun `when window size class provider maps width to local window width size class then passes`() = runComposeUiTest {
        var observed: WindowWidthSizeClass? = null
        setContent {
            Box(Modifier.size(1000.dp, 400.dp)) {
                WindowSizeClassProvider {
                    observed = LocalWindowWidthSizeClass.current
                }
            }
        }
        waitForIdle()
        expectThat(observed).isEqualTo(WindowWidthSizeClass.Expanded)
    }

    @Test
    fun `when platform system bar style renders without error on jvm then passes`() = runComposeUiTest {
        setContent {
            PlatformSystemBarStyle(
                darkTheme = false,
                backgroundColor = Color.White,
                webDarkThemeClass = "dark",
                webLightThemeClass = "light",
            )
            PlatformSystemBarStyle(darkTheme = true, backgroundColor = Color.Black)
        }
        waitForIdle()
    }

    @Test
    fun `when with native text input and auth field autofill are identity on jvm then passes`() {
        val options = KeyboardOptions.Default
        expectThat(options.withNativeTextInput()).isSameInstanceAs(options)

        val base = Modifier
        AuthFieldAutofill.entries.forEach { type ->
            expectThat(base.authFieldAutofill(type)).isSameInstanceAs(base)
        }
    }

    @Test
    fun `when selectable text scope composes children then passes`() = runComposeUiTest {
        setContent {
            SelectableTextScope {
                BasicText("selectable")
            }
        }
        waitForIdle()
    }

    @Test
    fun `when selectable text scope recomposes with stable content lambda then passes`() = runComposeUiTest {
        val generation = mutableStateOf(0)
        val stableChild: @Composable () -> Unit = @Composable { BasicText("selectable") }
        setContent {
            generation.value
            SelectableTextScope(content = stableChild)
        }
        waitForIdle()
        generation.value = 1
        waitForIdle()
    }

    @Test
    fun `when window size class provider recomposes with stable content lambda then passes`() = runComposeUiTest {
        val generation = mutableStateOf(0)
        val stableChild: @Composable () -> Unit = @Composable { BasicText("window") }
        setContent {
            generation.value
            WindowSizeClassProvider(content = stableChild)
        }
        waitForIdle()
        generation.value = 1
        waitForIdle()
    }

    @Test
    fun `when platform system bar style skips restart group on unchanged recomposition then passes`() = runComposeUiTest {
        val tick = mutableStateOf(0)
        setContent {
            tick.value
            PlatformSystemBarStyle(
                darkTheme = false,
                backgroundColor = Color.White,
                webDarkThemeClass = "dark",
                webLightThemeClass = "light",
            )
        }
        waitForIdle()
        tick.value = 1
        waitForIdle()
    }

    @Test
    fun `when theme mode and web splash helpers work on jvm then passes`() = runComposeUiTest {
        var light: Boolean? = null
        var dark: Boolean? = null
        var system: Boolean? = null
        var bootstrap: Boolean? = null

        setContent {
            light = rememberIsSystemInDarkTheme(ThemeMode.Light, webStorageKey = "theme")
            dark = rememberIsSystemInDarkTheme(ThemeMode.Dark)
            system = rememberIsSystemInDarkTheme(ThemeMode.System)
            bootstrap = rememberIsBootstrapWebInDarkTheme(webDarkThemeClass = "dark")
        }
        waitForIdle()

        expectThat(light).isEqualTo(false)
        expectThat(dark).isEqualTo(true)
        expectThat(system).isNotNull()
        expectThat(bootstrap).isNotNull()
        markWebSplashComposeReady()
    }
}
