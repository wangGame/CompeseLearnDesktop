package studio.csd.ui.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainViewModel : ViewModel(){
    private var _editorMenus = MutableStateFlow<Map<String, List<String>>>(
        mapOf(
            "文件(F)" to listOf("新建", "打开", "保存"),
            "编辑(E)" to listOf("撤销", "重做"),
            "视图(V)" to listOf("放大", "缩小", "重置缩放"),
            "工具(T)" to listOf("设置"),
            "帮助(H)" to listOf("关于")
        )
    )
    private var _openMenu = MutableStateFlow<String>(
        ""
    )
    private var _editorMenusSub = MutableStateFlow< List<String>>(
        listOf(
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1",
            "test1"
            )
    );

    val editorMenus = _editorMenus.asStateFlow()
    val openMenu = _openMenu.asStateFlow()
    val editorMenusSub = _editorMenusSub.asStateFlow()
    fun setOpenMenu(menu: String?) {
        _openMenu.value = menu ?: ""
    }




}
