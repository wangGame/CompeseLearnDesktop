package studio.csd.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Theme UI",
        state = rememberWindowState(width = 1100.dp, height = 700.dp)
    ) {
        MyApp()
    }
}

@Composable
fun MyApp() {

    var theme by remember {
        mutableStateOf<AppTheme>(AppTheme.Light)
    }

    AppThemeProvider(theme) {

        val colors = LocalAppColors.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(16.dp)
        ) {

            Text(
                text = "Compose 主题测试",
                color = colors.text
            )

            Button(
                onClick = {
                    theme = AppTheme.Dark
                }
            ) {
                Text("深色主题")
            }

            Button(
                onClick = {
                    theme = AppTheme.Blue
                }
            ) {
                Text("蓝色主题")
            }

            Button(
                onClick = {
                    theme = AppTheme.Light
                }
            ) {
                Text("浅色主题")
            }
        }
    }
}

val LocalAppColors = compositionLocalOf {
    AppTheme.Light.colors
}

@Composable
fun AppThemeProvider(
    theme: AppTheme,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalAppColors provides theme.colors
    ) {
        content()
    }
}