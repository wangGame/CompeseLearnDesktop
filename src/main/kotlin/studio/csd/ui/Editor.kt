package studio.csd.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import java.awt.Frame

@Composable
fun Editor(window: Frame) {
    val initialPath by remember { mutableStateOf<String>(""); }
    EditorContent(
        modifier = Modifier.fillMaxSize(),
        window = window
    )
}
