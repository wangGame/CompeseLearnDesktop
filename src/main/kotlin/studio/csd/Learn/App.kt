package studio.csd.Learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState


fun main() {
    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Compoese 布局实验室",
            state = rememberWindowState(width = 1100.dp, height = 780.dp)
        ){
            MaterialTheme {
                LayoutTest()
            }
        }
    }
}

@Composable
fun LayoutTest(){
    val pages = listOf<String>(
        "基础布局",
        "尺寸与约束",
        "Modifier",
        "滚动与网格",
        "自定义布局",
        "编辑器实战"
    )
    var page by remember { mutableIntStateOf(0) }
    Scaffold(topBar = {
        TopAppBar(title = { Text("布局实验室") })
    }) { inset ->
            Row(modifier = Modifier
                .fillMaxSize()
                .padding(inset)) {
                    Column( modifier = Modifier
                        .width(160.dp)
                        .fillMaxHeight()
                        .background(Color(0xFFF0F2F5))
                        .padding(8.dp)) {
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
private fun Basics(){
    Text("基础布局示例，Row、Column、Box 等。")
}

@Composable
private fun Sizes(){
    Text("尺寸与约束示例，Modifier.size、Modifier.fillMaxSize 等。")
}
@Composable
private fun Modifiers(){
    Text("Modifier 示例，Modifier.padding、Modifier.background 等。")
}
@Composable
private fun Scrolling(){
    Text("滚动与网格示例，LazyColumn、LazyRow 等。")
}

@Composable
private fun Custom(){
    Text("自定义布局示例，Layout、SubcomposeLayout 等。")
}

@Composable
private fun EditorExample(){
    Text("编辑器实战示例，组合布局与状态管理。")
}


