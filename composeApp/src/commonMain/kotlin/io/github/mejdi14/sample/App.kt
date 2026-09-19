package io.github.mejdi14.sample

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.mejdi14.sample.home.HomeScreen
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    var demoDark by rememberSaveable { mutableStateOf(false) }
    var homeDark by rememberSaveable { mutableStateOf(false) }
    var openRoute by rememberSaveable { mutableStateOf<String?>(null) }
    val gridState = rememberLazyGridState()

    val colors = if (demoDark) DarkColors else LightColors
    val materialColors = if (demoDark) {
        darkColors(
            primary = colors.accent,
            background = colors.background,
            surface = colors.surface,
            onSurface = colors.onSurface,
            onBackground = colors.onSurface,
        )
    } else {
        lightColors(
            primary = colors.accent,
            background = colors.background,
            surface = colors.surface,
            onSurface = colors.onSurface,
            onBackground = colors.onSurface,
        )
    }

    PlatformBackHandler(enabled = openRoute != null) { openRoute = null }

    MaterialTheme(colors = materialColors) {
        CompositionLocalProvider(
            LocalDemoColors provides colors,
            LocalDemoTheme provides DemoTheme(dark = demoDark, toggle = { demoDark = !demoDark }),
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
                Crossfade(targetState = openRoute, label = "screen") { route ->
                    val demo = dropdownDemos.firstOrNull { it.route == route }
                    if (demo == null) {
                        HomeScreen(
                            demos = dropdownDemos,
                            dark = homeDark,
                            onToggleTheme = { homeDark = !homeDark },
                            onOpenDemo = { openRoute = it.route },
                            gridState = gridState,
                        )
                    } else {
                        DemoScreen(demo = demo, onBack = { openRoute = null })
                    }
                }
            }
        }
    }
}
