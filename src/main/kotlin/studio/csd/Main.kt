package studio.csd

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import studio.csd.model.CsdDocument
import studio.csd.model.CsdDocument.SceneNode
import studio.csd.ui.Editor
import studio.csd.ui.EditorContent
import java.awt.FileDialog
import java.awt.Frame
import java.io.IOException
import java.nio.file.Path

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

