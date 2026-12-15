package studio.csd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import studio.csd.ui.theme.Palette
import java.awt.Cursor

@Composable
internal fun EditorWorkspace(
    controls: @Composable () -> Unit,
    resources: @Composable () -> Unit,
    canvas: @Composable () -> Unit,
    nodes: @Composable () -> Unit,
    output: @Composable () -> Unit,
    properties: @Composable () -> Unit
) {
    EditorSplit(Orientation.Horizontal, 0.24f,
        first = {
            EditorSplit(Orientation.Vertical, 0.53f,
                first = { EditorPanel("控件", controls) },
                second = { EditorPanel("资源", resources) }
            )
        },
        second = {
            EditorSplit(Orientation.Horizontal, 0.72f,
                first = {
                    EditorSplit(Orientation.Vertical, 0.73f,
                        first = { EditorPanel("画布", canvas) },
                        second = {
                            EditorSplit(Orientation.Horizontal, 0.28f,
                                first = { EditorPanel("节点树", nodes) },
                                second = { EditorPanel("输出与时间轴", output) }
                            )
                        }
                    )
                },
                second = { EditorPanel("属性", properties) }
            )
        }
    )
}

@Composable
private fun EditorSplit(
    orientation: Orientation,
    initialFraction: Float,
    first: @Composable () -> Unit,
    second: @Composable () -> Unit
) {
    var fraction by remember { mutableFloatStateOf(initialFraction) }
    val horizontal = orientation == Orientation.Horizontal

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val handleSize = 6.dp
        val available = ((if (horizontal) maxWidth else maxHeight) - handleSize).coerceAtLeast(0.dp)
        val minimum = if (horizontal) 112.dp else 80.dp
        val minimumFraction = (minimum.value / available.value.coerceAtLeast(1f)).coerceAtMost(0.45f)
        val current = fraction.coerceIn(minimumFraction, 1f - minimumFraction)
        val availablePx = with(LocalDensity.current) { available.toPx() }.coerceAtLeast(1f)
        val dragState = rememberDraggableState { delta ->
            fraction = (fraction.coerceIn(minimumFraction, 1f - minimumFraction) + delta / availablePx)
                .coerceIn(minimumFraction, 1f - minimumFraction)
        }
        val cursor = if (horizontal) Cursor.E_RESIZE_CURSOR else Cursor.N_RESIZE_CURSOR
        val handle = Modifier
            .background(Palette.line)
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(cursor)))
            .draggable(dragState, orientation)

        if (horizontal) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.width(available * current).fillMaxHeight()) { first() }
                Box(handle.width(handleSize).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight()) { second() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.height(available * current).fillMaxWidth()) { first() }
                Box(handle.height(handleSize).fillMaxWidth())
                Box(Modifier.weight(1f).fillMaxWidth()) { second() }
            }
        }
    }
}

@Composable
private fun EditorPanel(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(Palette.panel)) {
        PanelTitle(title)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun PanelTitle(title: String) {
    Label(
        title,
        modifier = Modifier.fillMaxWidth().background(Palette.header)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        bold = true
    )
}
