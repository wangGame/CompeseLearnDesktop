package studio.csd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import studio.csd.ui.theme.Palette
import java.awt.Window

private val editorMenus = mapOf(
    "文件(F)" to listOf("新建", "打开", "保存"),
    "编辑(E)" to listOf("撤销", "重做"),
    "视图(V)" to listOf("放大", "缩小", "重置缩放"),
    "工具(T)" to listOf("设置"),
    "帮助(H)" to listOf("关于")
)

@Composable
fun EditorContent(modifier: Modifier, window: Window? = null) {
    var openMenu by remember { mutableStateOf<String?>(null) }
    Surface(modifier) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                editorMenus.forEach { (title, items) ->
                    Box {
                        val expanded = openMenu == title
                        LabelBtn(
                            title,
                            color = if (expanded) Palette.accent else null,
                            onClick = { openMenu = title }
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { openMenu = null }
                        ) {
                            items.forEach { item ->
                                DropdownMenuItem(onClick = {
                                    openMenu = null

                                }) {
                                    Label(item)
                                }
                            }
                        }
                    }
                }
            }
            EditorWorkspace(
                controls = {},
                resources = { ResourceBrowser(window) },
                canvas = {},
                nodes = {},
                output = {},
                properties = {}
            )
        }
    }
}
