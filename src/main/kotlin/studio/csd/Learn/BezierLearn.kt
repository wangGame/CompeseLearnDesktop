package studio.csd.Learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Slider
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application


fun main() = application{
    Window(
        onCloseRequest = ::exitApplication,
        title = "Bezier Curve Editor",
        content = {
            MaterialTheme {
                BezierLearn()
            }
        }
    )
}

private fun initialPoints(degree: Int): List<Offset>{
    if (degree == 2) {
        return listOf(Offset(.15f,.75f), Offset(.5f,.15f), Offset(.85f,.75f))
    } else {
        return listOf(Offset(.15f,.75f), Offset(.3f,.1f), Offset(.7f,.9f), Offset(.85f,.25f))
    }
}


private fun mix(a: Offset, b: Offset, t: Float) = a + (b - a) * t

private fun levels(points: List<Offset>, t: Float): List<List<Offset>> {
    val result = mutableListOf(points)
    while (result.last().size > 1) {
        result.add(result.last().zipWithNext { a, b -> mix(a,b,t) })
    }
    return result
}

@Composable
fun SliderTest() {
    var value by remember { mutableFloatStateOf(0.5f) }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("当前值：$value")

        Slider(
            value = value,
            onValueChange = { value = it },
            valueRange = 0f..1f
        )
    }
}
@Composable
fun BezierLearn() {
    var degree by remember { mutableStateOf(3) }
    var points by remember { mutableStateOf(initialPoints(degree)) }
    var t by remember { mutableStateOf(.5f) }
    var guides by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf(-1) }
    var viewport by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }
    val clipboard = LocalClipboardManager.current
    val export = remember(points, viewport) {
        if (points.isEmpty()) "" else {
            fun p(i: Int): String {
                val v = points[i]
                return "${v.x * viewport.width}f, ${v.y * viewport.height}f"
            }
            "val path = Path().apply {\n    moveTo(${p(0)})\n    " +
                    (if (points.size == 3) "quadraticBezierTo(${p(1)}, ${p(2)})"
                    else "cubicTo(${p(1)}, ${p(2)}, ${p(3)})") + "\n}"
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp) ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)){
            Button(onClick = {}){
                Text("Quadratic")
            }
            Button(onClick = {}){
                Text("Cubic")
            }

            OutlinedButton(onClick = { points = initialPoints(degree) }) {
                Text("Reset")
            }
            OutlinedButton(onClick = { points = emptyList() }) { Text("Clear") }
            OutlinedButton(enabled = points.isNotEmpty(), onClick = {
                clipboard.setText(AnnotatedString(export))
            }) { Text("Copy Kotlin") }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = guides, onCheckedChange = { guides = it })
            Text("De Casteljau")
            Spacer(Modifier.width(16.dp))
            Text("t = ${(t * 100).toInt() / 100f}",modifier = Modifier.width(100.dp),
                textAlign = TextAlign.Center)
            Slider(value = t, onValueChange = { t = it }, modifier = Modifier.weight(1f))
        }
        Text("Drag a control point, or drag empty space to create a new curve.")
        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(Modifier.weight(1f).fillMaxHeight(), color = Color(0xFF17212B)) {
                Canvas(Modifier.fillMaxSize()
                    .then(Modifier.pointerInput(degree) {
                        fun normalized(p: Offset) = Offset(
                            (p.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                            (p.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f))
                        var origin = Offset.Zero
                        var creating = false
                        detectDragGestures(
                            onDragStart = { p ->
                                origin = normalized(p)
                                selected = points.indices.minByOrNull { i ->
                                    val v = points[i]
                                    (Offset(v.x * size.width, v.y * size.height) - p).getDistance()
                                }?.takeIf { i ->
                                    val v = points[i]
                                    (Offset(v.x * size.width, v.y * size.height) - p).getDistance() <= 20.dp.toPx()
                                } ?: -1
                                creating = selected < 0
                                if (creating) points = List(degree + 1) { origin }
                            },
                            onDragEnd = { selected = -1 },
                            onDragCancel = { selected = -1 }
                        ) { change, _ ->
                            change.consume()
                            val p = normalized(change.position)
                            if (creating) {
                                val d = p - origin
                                val bend = Offset(-d.y, d.x) * .35f
                                points = if (degree == 2)
                                    listOf(origin, mix(origin, p, .5f) + bend, p)
                                else listOf(origin, mix(origin, p, .33f) + bend,
                                    mix(origin, p, .67f) - bend, p)
                            } else if (selected in points.indices) {
                                points = points.toMutableList().apply { set(selected,p) }
                            }
                        }
                    })
                    .onSizeChanged { viewport = it }
                ) {
                    fun pixel(p: Offset) = Offset(p.x * size.width, p.y * size.height)
                    for (i in 1..9) {
                        val x = size.width * i / 10f
                        val y = size.height * i / 10f
                        drawLine(Color.White.copy(alpha=.08f), Offset(x,0f), Offset(x,size.height))
                        drawLine(Color.White.copy(alpha=.08f), Offset(0f,y), Offset(size.width,y))
                    }
                    if (points.isNotEmpty()) {
                        val p = points.map(::pixel)
                        p.zipWithNext { a,b -> drawLine(Color.Gray,a,b,2.dp.toPx()) }
                        val path = Path().apply {
                            moveTo(p[0].x,p[0].y)
                            if (p.size == 3) quadraticBezierTo(p[1].x,p[1].y,p[2].x,p[2].y)
                            else cubicTo(p[1].x,p[1].y,p[2].x,p[2].y,p[3].x,p[3].y)
                        }
                        drawPath(path, Color(0xFF54D6FF), style = Stroke(3.dp.toPx()))
                        val construction = levels(p, t)
                        if (guides) construction.drop(1).dropLast(1).forEachIndexed { i, row ->
                            val color = if (i == 0) Color.Yellow else Color.Magenta
                            row.zipWithNext { a,b -> drawLine(color,a,b,2.dp.toPx()) }
                            row.forEach { drawCircle(color,4.dp.toPx(),it) }
                        }
                        drawCircle(Color.Green,6.dp.toPx(),construction.last().first())
                        p.forEachIndexed { i, v ->
                            drawCircle(if (selected == i) Color.Yellow else Color.White, 9.dp.toPx(),v)
                            drawCircle(Color(0xFF17212B),5.dp.toPx(),v)
                        }
                    }
                }
            }
            Column(Modifier.width(240.dp).fillMaxHeight()) {
                Text("Control points", style = MaterialTheme.typography.h6)
                points.forEachIndexed { i,p ->
                    Text("P$i: (${(p.x*viewport.width).toInt()}, ${(p.y*viewport.height).toInt()})")
                }
                Spacer(Modifier.height(16.dp))
                Text("Kotlin Path", style = MaterialTheme.typography.h6)
                Text(export, style = MaterialTheme.typography.body2)
            }
        }
    }
}