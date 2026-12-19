package studio.csd.test

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import studio.csd.Learn.blue
import studio.csd.Learn.green
import studio.csd.Learn.orange

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose 布局实验室",
        state = rememberWindowState(width = 1100.dp, height = 780.dp)
    ) {
        MaterialTheme {
            LayoutDemo()
        }
    }
}


@Composable
private fun Tile(text: String, modifier: Modifier = Modifier, color: Color = blue) {
    Box(
        modifier.background(color, RoundedCornerShape(5.dp)).padding(6.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color(0xFF203040)) }
}

@Composable
private fun Section(title: String, description: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), elevation = 2.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.h6)
            Text(description, style = MaterialTheme.typography.body2)
            content()
        }
    }
}

@Composable
fun LayoutDemo() {
    val pages = listOf("基础布局", "尺寸与约束", "Modifier", "滚动与网格", "自定义布局", "编辑器实战")
    var page by remember { mutableStateOf(0) }
    Scaffold(topBar = { TopAppBar(title = { Text("Compose Desktop 布局实验室") }) }) { inset ->
        Row(Modifier.fillMaxSize().padding(inset)) {
            Column(Modifier.width(160.dp).fillMaxHeight().background(Color(0xFFF0F2F5)).padding(8.dp)) {
                pages.forEachIndexed { index, name ->
                    TextButton(onClick = { page = index }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (page == index) "● $name" else name)
                    }
                }
            }
            Divider(Modifier.fillMaxHeight().width(1.dp))
            key(page) {
                Column(
                    Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    when (page) {
                        0 -> Basics()
                        1 -> Sizes()
                        2 -> Modifiers()
                        3 -> Scrolling()
                        4 -> Custom()
                        5 -> EditorExample()
                    }
                }
            }
        }
    }
}

@Composable
private fun Basics() {
    Section("Row：水平排列", "Arrangement 控制主轴，Alignment 控制交叉轴；不同宽度可观察间距差异。") {
        val arrangements = listOf(
            "Start" to Arrangement.Start,
            "Center" to Arrangement.Center,
            "End" to Arrangement.End,
            "SpaceBetween" to Arrangement.SpaceBetween,
            "SpaceAround" to Arrangement.SpaceAround,
            "SpaceEvenly" to Arrangement.SpaceEvenly,
            "spacedBy" to Arrangement.spacedBy(12.dp)
        )
        arrangements.forEach { (name, arrangement) ->
            Text(name)
            Row(
                Modifier.fillMaxWidth().height(58.dp).border(1.dp, Color.Gray),
                horizontalArrangement = arrangement, verticalAlignment = Alignment.CenterVertically
            ) {
                Tile("A", Modifier.size(42.dp));
                Tile("B", Modifier.size(76.dp, 44.dp), green);
                Tile(
                "C",
                Modifier.size(52.dp, 32.dp),
                orange
            )
            }
        }
    }
    Section("Column / weight / Spacer", "weight 分配剩余空间；fill=false 不强制填满份额。") {
        Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(
                Modifier.weight(1f).fillMaxHeight().border(1.dp, Color.Gray),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Tile("Top"); Tile("Center");
                Tile("End", Modifier.align(Alignment.End))
            }
            Column(Modifier.weight(2f).fillMaxHeight()) {
                Tile("固定 36", Modifier.fillMaxWidth().height(36.dp))
                Tile("weight 1", Modifier.weight(1f).fillMaxWidth(), green)
                Tile("weight 2", Modifier.weight(2f).fillMaxWidth(), orange)
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Tile("左"); Spacer(Modifier.weight(1f)); Tile("右")
        }
        Row(Modifier.fillMaxWidth()) {
            Tile("fill=false", Modifier.weight(1f, fill = false)); Tile(
            "fill=true",
            Modifier.weight(1f),
            green
        )
        }
        Row {
            Text("大字", fontSize = 28.sp, modifier = Modifier.alignByBaseline()); Text(
            "基线对齐",
            modifier = Modifier.alignByBaseline()
        )
        }
    }
    Section("Box：九宫格对齐与叠放", "BoxScope.align 覆盖默认 contentAlignment；matchParentSize 不参与决定 Box 尺寸。") {
        Box(Modifier.fillMaxWidth().height(180.dp).border(1.dp, Color.Gray)) {
            Box(Modifier.matchParentSize().background(Color(0xFFF5F5F5)))
            listOf(
                Alignment.TopStart,
                Alignment.TopCenter,
                Alignment.TopEnd,
                Alignment.CenterStart,
                Alignment.Center,
                Alignment.CenterEnd,
                Alignment.BottomStart,
                Alignment.BottomCenter,
                Alignment.BottomEnd
            )
                .forEachIndexed { i, a -> Tile("${i + 1}", Modifier.align(a).size(38.dp)) }
        }
    }
}

@Composable
private fun Sizes() {
    Section("尺寸约束", "拖动滑块改变父容器宽度，观察 fill、sizeIn、wrapContent 与 requiredSize。") {
        var width by remember { mutableStateOf(300f) }
        Slider(width, { width = it }, valueRange = 120f..480f)
        Text("父容器 ${width.toInt()} dp")
        Column(Modifier.width(width.dp).border(1.dp, Color.Gray), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile("fillMaxWidth(.7f)", Modifier.fillMaxWidth(.7f))
            Tile("width(180)", Modifier.width(180.dp))
            Tile("sizeIn(80..200)", Modifier.sizeIn(minWidth = 80.dp, maxWidth = 200.dp))
            Tile("defaultMinSize", Modifier.defaultMinSize(minWidth = 100.dp))
            Tile("wrapContent", Modifier.fillMaxWidth().wrapContentWidth(Alignment.End))
            Box(Modifier.fillMaxWidth().height(45.dp).clip(RoundedCornerShape(0.dp))) {
                Tile(
                    "requiredWidth(360)",
                    Modifier.requiredWidth(360.dp)
                )
            }
            Tile("aspectRatio(4)", Modifier.fillMaxWidth().aspectRatio(4f))
        }
    }
    Section("BoxWithConstraints：响应式布局", "根据实际收到的 maxWidth 切换布局，而不是读取屏幕宽度。") {
        var width by remember { mutableStateOf(400f) }
        Slider(width, { width = it }, valueRange = 140f..600f)
        BoxWithConstraints(Modifier.width(width.dp).border(1.dp, Color.Gray)) {
            if (maxWidth < 300.dp) Column { Tile("窄屏 A"); Tile("窄屏 B") }
            else Row { Tile("宽屏 A", Modifier.weight(1f)); Tile("宽屏 B", Modifier.weight(1f), green) }
        }
    }
    Section("IntrinsicSize", "让 Row 高度取子项最小固有高度的最大值，分隔线填满该高度。") {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Text("短文本", Modifier.weight(1f).padding(8.dp)); Divider(Modifier.fillMaxHeight().width(1.dp))
            Text("多行文本\n第二行\n第三行", Modifier.weight(1f).padding(8.dp))
        }
    }
}

@Composable
private fun Modifiers() {
    Section("Modifier 顺序", "从外向内包装：background 在 padding 前后会产生不同绘制范围。") {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("背景 → padding", Modifier.background(blue).padding(20.dp))
            Text("padding → 背景", Modifier.padding(20.dp).background(green))
        }
        var count by remember { mutableStateOf(0) }
        Text("点击次数 $count；点击边缘比较命中区域")
        Row {
            Text("click → padding", Modifier.clickable { count++ }.padding(20.dp).background(blue))
            Text("padding → click", Modifier.padding(20.dp).clickable { count++ }.background(green))
        }
    }
    Section(
        "offset / absoluteOffset / zIndex / clip",
        "offset 只移动放置位置，不改变兄弟节点占位；zIndex 控制同父节点绘制顺序。"
    ) {
        var front by remember { mutableStateOf(true) }
        Button(onClick = { front = !front }) { Text("切换叠放顺序") }
        Box(Modifier.fillMaxWidth().height(125.dp).border(1.dp, Color.Gray)) {
            Tile("A", Modifier.size(100.dp).offset(12.dp, 8.dp).zIndex(if (front) 1f else 0f))
            Tile("B", Modifier.size(100.dp).absoluteOffset(65.dp, 20.dp), orange)
            Box(Modifier.align(Alignment.CenterEnd).size(70.dp).clip(RoundedCornerShape(35.dp)).background(green))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Scrolling() {
    Section("普通滚动与 LazyRow / LazyColumn", "同方向嵌套滚动必须提供有限高度；Lazy 容器按需组合可见项。") {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(15) { Tile("普通 $it", Modifier.width(100.dp)) }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(8.dp)) {
            items(100) { Tile("Lazy $it", Modifier.width(100.dp)) }
        }
        val state = rememberLazyListState()
        Text("首个可见项：${state.firstVisibleItemIndex}")
        LazyColumn(
            Modifier.fillMaxWidth().height(150.dp),
            state = state,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(100, key = { it }) { Tile("Item $it", Modifier.fillMaxWidth()) }
        }
    }
    Section("LazyVerticalGrid / LazyHorizontalGrid", "Adaptive 自动计算列数；Fixed 固定行数；GridItemSpan 可跨列。") {
        LazyVerticalGrid(
            GridCells.Adaptive(100.dp), Modifier.fillMaxWidth().height(200.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { Tile("跨全部列", color = green) }
            items(40) { Tile("$it", Modifier.height(42.dp)) }
        }
        LazyHorizontalGrid(
            GridCells.Fixed(2),
            Modifier.fillMaxWidth().height(90.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(40) { Tile("$it", Modifier.width(80.dp)) }
        }
    }
    Section("FlowRow / FlowColumn", "空间不足自动换行或换列，适合标签布局。") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(18) { Tile("标签 $it", Modifier.width((60 + it % 4 * 22).dp)) }
        }
        FlowColumn(
            Modifier.height(100.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(8) { Tile("$it") }
        }
    }
}

@Composable
private fun Custom() {
    Section("自定义 Layout：等中心距离", "测量每个子项一次，按最大子项宽度预留两端；空间不足时可能重叠。") {
        EqualCenters(Modifier.fillMaxWidth().height(75.dp).border(1.dp, Color.Gray)) {
            Tile("A", Modifier.width(40.dp)); Tile("BBBB", Modifier.width(100.dp)); Tile(
            "C",
            Modifier.width(55.dp)
        ); Tile("DD", Modifier.width(70.dp))
        }
    }
    Section("Modifier.layout：自定义测量与放置", "给内容增加 12dp 左侧空间，遵守父约束。") {
        Tile("自定义 layout", Modifier.layout { measurable, constraints ->
            val extra = 12.dp.roundToPx().coerceAtMost(constraints.maxWidth)
            val p = measurable.measure(
                constraints.copy(
                    minWidth = 0,
                    maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth - extra else Constraints.Infinity
                )
            )
            layout((p.width + extra).coerceIn(constraints.minWidth, constraints.maxWidth), p.height) {
                p.placeRelative(
                    extra,
                    0
                )
            }
        }.border(1.dp, Color.Gray))
    }
}

@Composable
private fun EqualCenters(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val children = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
        val widest = children.maxOfOrNull { it.width } ?: 0
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else children.sumOf { it.width }
            .coerceAtLeast(constraints.minWidth)
        val height = (children.maxOfOrNull { it.height } ?: 0).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout(width, height) {
            children.forEachIndexed { i, p ->
                val center =
                    if (children.size == 1) width / 2f else widest / 2f + (width - widest).toFloat() * i / (children.size - 1)
                p.placeRelative((center - p.width / 2f).toInt(), (height - p.height) / 2)
            }
        }
    }
}

@Composable
private fun EditorExample() {
    Section("编辑器工作台：固定边栏 + 权重画布 + 底部时间轴", "滑块改变边栏宽度；画布自动占用剩余空间。") {
        var side by remember { mutableStateOf(120f) }
        var show by remember { mutableStateOf(true) }
        Slider(side, { side = it }, valueRange = 70f..180f)
        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(show, { show = it }); Text("显示属性面板") }
        Column(Modifier.fillMaxWidth().height(350.dp).border(1.dp, Color.Gray)) {
            Tile("工具栏", Modifier.fillMaxWidth().height(36.dp))
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Tile("节点树", Modifier.width(side.dp).fillMaxHeight(), green)
                Box(
                    Modifier.weight(1f).fillMaxHeight().background(Color(0xFFE9EDF2)),
                    contentAlignment = Alignment.Center
                ) {
                    Tile("画布", Modifier.fillMaxWidth(.7f).aspectRatio(1.5f))
                }
                if (show) Tile("属性", Modifier.width(90.dp).fillMaxHeight(), orange)
            }
            Tile("时间轴", Modifier.fillMaxWidth().height(65.dp), green)
            Tile("状态栏", Modifier.fillMaxWidth().height(30.dp))
        }
    }
}
