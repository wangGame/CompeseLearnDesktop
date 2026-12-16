package studio.csd

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.size
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import studio.csd.ui.Editor
import studio.csd.ui.EditorContent

private val editorColors = darkColors(primary = Color(0xFF89CFBF))

fun main(args: Array<String>) = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LibGdxGui",
        state = rememberWindowState(width = 1100.dp, height = 700.dp)
    ) {
        MaterialTheme(colors = editorColors) {
            Editor(window)
        }
    }
}

@Preview
@Composable
fun EditorPreview() {
    MaterialTheme(colors = editorColors) {
        EditorContent(
            modifier = Modifier.size(1100.dp, 700.dp)
        )
    }
}

