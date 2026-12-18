
package studio.csd.todo

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Base64
import java.util.UUID

// ============================================================
// 1. 数据模型
// ============================================================

private data class Task(
    val id: String,
    val title: String,
    val category: String,
    val priority: String,
    val done: Boolean = false
)

private val categories = listOf("Work", "Personal", "Study")
private val priorities = listOf("High", "Normal", "Low")

private val store = Path.of(
    System.getProperty("user.home"),
    ".compose-todo",
    "tasks.tsv"
)

private val settingsFile = Path.of(
    System.getProperty("user.home"),
    ".compose-todo",
    "settings.txt"
)

// ============================================================
// 2. 主题模型
// ============================================================

private enum class ThemeType(
    val displayName: String
) {
    LIGHT("浅色主题"),
    DARK("深色主题"),
    GREEN("护眼绿色")
}

private data class TodoPalette(
    val background: Color,
    val sidebar: Color,
    val card: Color,
    val primary: Color,
    val text: Color,
    val secondaryText: Color,
    val border: Color,
    val high: Color,
    val highBg: Color,
    val normal: Color,
    val normalBg: Color,
    val low: Color,
    val lowBg: Color,
    val success: Color,
    val successBg: Color,
    val selectedBg: Color,
    val input: Color
)

private val LightPalette = TodoPalette(
    background = Color(0xFFF5F7FB),
    sidebar = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    primary = Color(0xFF536DFE),
    text = Color(0xFF252B3B),
    secondaryText = Color(0xFF9299A9),
    border = Color(0xFFE9ECF2),
    high = Color(0xFFE45B65),
    highBg = Color(0xFFFFEEEE),
    normal = Color(0xFF477FE8),
    normalBg = Color(0xFFEDF3FF),
    low = Color(0xFF9299A9),
    lowBg = Color(0xFFF0F1F4),
    success = Color(0xFF36AE83),
    successBg = Color(0xFFE9F8F1),
    selectedBg = Color(0xFFECEFFF),
    input = Color(0xFFFFFFFF)
)

private val DarkPalette = TodoPalette(
    background = Color(0xFF171A23),
    sidebar = Color(0xFF1E2230),
    card = Color(0xFF252A38),
    primary = Color(0xFF8495FF),
    text = Color(0xFFE8EAF2),
    secondaryText = Color(0xFF9BA3B7),
    border = Color(0xFF383F50),
    high = Color(0xFFFF858C),
    highBg = Color(0xFF482D38),
    normal = Color(0xFF82AAFF),
    normalBg = Color(0xFF293B59),
    low = Color(0xFFADB4C4),
    lowBg = Color(0xFF343A49),
    success = Color(0xFF63CBA0),
    successBg = Color(0xFF244638),
    selectedBg = Color(0xFF303B62),
    input = Color(0xFF252A38)
)

private val GreenPalette = TodoPalette(
    background = Color(0xFFEDF3E9),
    sidebar = Color(0xFFF8FAF4),
    card = Color(0xFFFFFEF9),
    primary = Color(0xFF54865B),
    text = Color(0xFF304536),
    secondaryText = Color(0xFF829486),
    border = Color(0xFFDCE7D8),
    high = Color(0xFFC45D55),
    highBg = Color(0xFFF9EAE5),
    normal = Color(0xFF648B9B),
    normalBg = Color(0xFFE7F0F1),
    low = Color(0xFF89968A),
    lowBg = Color(0xFFEAEFE7),
    success = Color(0xFF54865B),
    successBg = Color(0xFFE0EDE0),
    selectedBg = Color(0xFFDDEBDD),
    input = Color(0xFFFFFEF9)
)

private fun paletteOf(type: ThemeType): TodoPalette {
    return when (type) {
        ThemeType.LIGHT -> LightPalette
        ThemeType.DARK -> DarkPalette
        ThemeType.GREEN -> GreenPalette
    }
}

// 组件统一通过这里取得主题
private val LocalTodoPalette = staticCompositionLocalOf {
    LightPalette
}

// ============================================================
// 3. 数据存储
// ============================================================

private fun encode(s: String): String {
    return Base64.getEncoder()
        .encodeToString(s.toByteArray(Charsets.UTF_8))
}

private fun decode(s: String): String {
    return String(
        Base64.getDecoder().decode(s),
        Charsets.UTF_8
    )
}

private fun load(): List<Task> {
    if (!Files.exists(store)) return emptyList()

    return Files.readAllLines(store).map { line ->
        val p = line.split('\t')

        require(p.size == 5) {
            "Invalid task data"
        }

        Task(
            id = p[0],
            title = decode(p[1]),
            category = decode(p[2]),
            priority = p[3],
            done = p[4].toBooleanStrict()
        )
    }
}

private fun save(tasks: List<Task>) {
    Files.createDirectories(store.parent)

    val temp = Files.createTempFile(
        store.parent,
        "tasks",
        ".tmp"
    )

    try {
        val lines = tasks.map {
            listOf(
                it.id,
                encode(it.title),
                encode(it.category),
                it.priority,
                it.done.toString()
            ).joinToString("\t")
        }

        Files.write(temp, lines)

        Files.move(
            temp,
            store,
            StandardCopyOption.REPLACE_EXISTING
        )
    } finally {
        Files.deleteIfExists(temp)
    }
}

// ============================================================
// 4. 主题配置持久化
// ============================================================

private fun loadTheme(): ThemeType {
    return runCatching {
        if (!Files.exists(settingsFile)) {
            ThemeType.LIGHT
        } else {
            ThemeType.valueOf(
                Files.readString(settingsFile).trim()
            )
        }
    }.getOrDefault(ThemeType.LIGHT)
}

private fun saveTheme(type: ThemeType) {
    Files.createDirectories(settingsFile.parent)

    val temp = Files.createTempFile(
        settingsFile.parent,
        "theme",
        ".tmp"
    )

    try {
        Files.writeString(temp, type.name)

        Files.move(
            temp,
            settingsFile,
            StandardCopyOption.REPLACE_EXISTING
        )
    } finally {
        Files.deleteIfExists(temp)
    }
}

// ============================================================
// 5. 程序入口
// ============================================================

fun main() = application {

    Window(
        onCloseRequest = ::exitApplication,
        title = "TODO Studio",
        state = WindowState(
            size = androidx.compose.ui.unit.DpSize(
                1100.dp,
                760.dp
            )
        )
    ) {
        TodoApp()
    }
}

// ============================================================
// 6. 主界面
// ============================================================

@Composable
private fun TodoApp() {

    var theme by remember {
        mutableStateOf(loadTheme())
    }

    val palette = paletteOf(theme)

    MaterialTheme(
        colors = if (theme == ThemeType.DARK) {
            darkColors(
                primary = palette.primary,
                secondary = palette.success,
                background = palette.background,
                surface = palette.card,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        } else {
            lightColors(
                primary = palette.primary,
                secondary = palette.success,
                background = palette.background,
                surface = palette.card,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        },
        shapes = Shapes(
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp)
        )
    ) {
        CompositionLocalProvider(
            LocalTodoPalette provides palette
        ) {
            TodoMain(
                theme = theme,
                onThemeChange = { next ->
                    runCatching {
                        saveTheme(next)
                    }.onSuccess {
                        theme = next
                    }
                }
            )
        }
    }
}

// ============================================================
// 7. 业务主界面
// ============================================================

@Composable
private fun TodoMain(
    theme: ThemeType,
    onThemeChange: (ThemeType) -> Unit
) {

    val p = LocalTodoPalette.current

    val loaded = remember {
        runCatching { load() }
    }

    var tasks by remember {
        mutableStateOf(
            loaded.getOrDefault(emptyList())
        )
    }

    var error by remember {
        mutableStateOf(
            loaded.exceptionOrNull()?.message
        )
    }

    var filter by remember {
        mutableStateOf("All")
    }

    var categoryFilter by remember {
        mutableStateOf("All categories")
    }

    var search by remember {
        mutableStateOf("")
    }

    var editing by remember {
        mutableStateOf<Task?>(null)
    }

    var deleting by remember {
        mutableStateOf<Task?>(null)
    }

    fun update(next: List<Task>): Boolean {

        if (loaded.isFailure) {
            error = "无法读取原有任务数据。"
            return false
        }

        return runCatching {
            save(next)
        }.fold(
            onSuccess = {
                tasks = next
                error = null
                true
            },
            onFailure = {
                error = "保存失败：${it.message}"
                false
            }
        )
    }

    val visible = tasks
        .filter { task ->

            val matchStatus =
                filter == "All" ||
                        (filter == "Completed") == task.done

            val matchCategory =
                categoryFilter == "All categories" ||
                        task.category == categoryFilter

            val matchSearch =
                task.title.contains(search, true)

            matchStatus && matchCategory && matchSearch
        }
        .sortedWith(
            compareBy<Task> { it.done }
                .thenBy {
                    priorities.indexOf(it.priority)
                }
        )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
    ) {

        TodoSidebar(
            filter = filter,
            categoryFilter = categoryFilter,
            tasks = tasks,
            theme = theme,
            onFilterChange = {
                filter = it
            },
            onCategoryChange = {
                categoryFilter = it
            },
            onThemeChange = onThemeChange
        )

        TodoContent(
            tasks = tasks,
            visible = visible,
            filter = filter,
            search = search,
            error = error,
            onSearchChange = {
                search = it
            },
            onCreate = {
                editing = Task(
                    UUID.randomUUID().toString(),
                    "",
                    categories.first(),
                    "Normal"
                )
            },
            onToggle = { task, done ->
                update(
                    tasks.map {
                        if (it.id == task.id) {
                            it.copy(done = done)
                        } else it
                    }
                )
            },
            onEdit = {
                editing = it
            },
            onDelete = {
                deleting = it
            }
        )
    }

    editing?.let { task ->

        key(task.id) {

            TaskEditorDialog(
                task = task,
                onDismiss = {
                    editing = null
                },
                onSave = { updated ->

                    val exists = tasks.any {
                        it.id == updated.id
                    }

                    val next = if (exists) {
                        tasks.map {
                            if (it.id == updated.id) updated
                            else it
                        }
                    } else {
                        tasks + updated
                    }

                    if (update(next)) {
                        editing = null
                    }
                }
            )
        }
    }

    deleting?.let { task ->

        AlertDialog(
            onDismissRequest = {
                deleting = null
            },
            title = {
                Text("Delete task?")
            },
            text = {
                Text(task.title)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (update(
                                tasks.filterNot {
                                    it.id == task.id
                                }
                            )) {
                            deleting = null
                        }
                    }
                ) {
                    Text(
                        "Delete",
                        color = p.high
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        deleting = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ============================================================
// 8. 左侧导航
// ============================================================

@Composable
private fun TodoSidebar(
    filter: String,
    categoryFilter: String,
    tasks: List<Task>,
    theme: ThemeType,
    onFilterChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onThemeChange: (ThemeType) -> Unit
) {

    val p = LocalTodoPalette.current

    Surface(
        modifier = Modifier
            .width(225.dp)
            .fillMaxHeight(),
        color = p.sidebar,
        elevation = 2.dp
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            p.primary,
                            RoundedCornerShape(11.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "T",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(10.dp))

                Column {
                    Text(
                        "TODO Studio",
                        color = p.text,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Text(
                        "WORKSPACE",
                        color = p.secondaryText,
                        fontSize = 9.sp
                    )
                }
            }

            Spacer(Modifier.height(35.dp))

            SidebarTitle("TASKS")

            Spacer(Modifier.height(10.dp))

            NavigationItem(
                "All Tasks",
                filter == "All",
                tasks.size
            ) {
                onFilterChange("All")
            }

            NavigationItem(
                "Active",
                filter == "Active",
                tasks.count { !it.done }
            ) {
                onFilterChange("Active")
            }

            NavigationItem(
                "Completed",
                filter == "Completed",
                tasks.count { it.done }
            ) {
                onFilterChange("Completed")
            }

            Spacer(Modifier.height(28.dp))

            SidebarTitle("CATEGORIES")

            Spacer(Modifier.height(10.dp))

            NavigationItem(
                "All Categories",
                categoryFilter == "All categories"
            ) {
                onCategoryChange("All categories")
            }

            categories.forEach {
                NavigationItem(
                    it,
                    categoryFilter == it
                ) {
                    onCategoryChange(it)
                }
            }

            Spacer(Modifier.weight(1f))

            Divider(color = p.border)

            Spacer(Modifier.height(15.dp))

            SidebarTitle("APPEARANCE")

            Spacer(Modifier.height(10.dp))

            ThemeSelector(
                current = theme,
                onChange = onThemeChange
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "Desktop Task Manager",
                fontSize = 11.sp,
                color = p.secondaryText
            )

            Text(
                "Version 1.0",
                fontSize = 10.sp,
                color = p.secondaryText
            )
        }
    }
}

@Composable
private fun SidebarTitle(title: String) {

    val p = LocalTodoPalette.current

    Text(
        title,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = p.secondaryText,
        letterSpacing = 1.2.sp
    )
}

@Composable
private fun NavigationItem(
    title: String,
    selected: Boolean,
    count: Int? = null,
    onClick: () -> Unit
) {

    val p = LocalTodoPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .background(
                if (selected) p.selectedBg
                else Color.Transparent,
                RoundedCornerShape(9.dp)
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = 12.dp,
                vertical = 11.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            Modifier
                .size(7.dp)
                .background(
                    if (selected) p.primary else p.border,
                    RoundedCornerShape(50)
                )
        )

        Spacer(Modifier.width(11.dp))

        Text(
            title,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            color = if (selected) p.primary else p.text,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else FontWeight.Normal
        )

        if (count != null) {
            Text(
                count.toString(),
                fontSize = 11.sp,
                color = p.secondaryText
            )
        }
    }
}

// ============================================================
// 9. 主题选择器
// ============================================================

@Composable
private fun ThemeSelector(
    current: ThemeType,
    onChange: (ThemeType) -> Unit
) {

    val p = LocalTodoPalette.current

    var expanded by remember {
        mutableStateOf(false)
    }

    Box {

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = true
                },
            color = p.input,
            shape = RoundedCornerShape(9.dp),
            border = BorderStroke(1.dp, p.border)
        ) {

            Row(
                modifier = Modifier.padding(11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    when (current) {
                        ThemeType.LIGHT -> "☀"
                        ThemeType.DARK -> "◐"
                        ThemeType.GREEN -> "●"
                    },
                    color = p.primary,
                    fontSize = 17.sp
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    current.displayName,
                    modifier = Modifier.weight(1f),
                    color = p.text,
                    fontSize = 12.sp
                )

                Text(
                    "⌄",
                    color = p.secondaryText
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier
                .background(p.card)
        ) {

            ThemeType.entries.forEach { type ->

                DropdownMenuItem(
                    onClick = {
                        onChange(type)
                        expanded = false
                    }
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Box(
                            Modifier
                                .size(15.dp)
                                .background(
                                    paletteOf(type).primary,
                                    RoundedCornerShape(50)
                                )
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            type.displayName,
                            color = p.text
                        )

                        if (current == type) {
                            Spacer(Modifier.width(12.dp))

                            Text(
                                "✓",
                                color = p.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// 10. 主内容
// ============================================================

@Composable
private fun TodoContent(
    tasks: List<Task>,
    visible: List<Task>,
    filter: String,
    search: String,
    error: String?,
    onSearchChange: (String) -> Unit,
    onCreate: () -> Unit,
    onToggle: (Task, Boolean) -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {

    val p = LocalTodoPalette.current

    val total = tasks.size
    val completed = tasks.count { it.done }
    val remaining = total - completed

    val progress = if (total == 0) {
        0f
    } else {
        completed.toFloat() / total
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(p.background)
            .padding(30.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    when (filter) {
                        "Active" -> "Active Tasks"
                        "Completed" -> "Completed Tasks"
                        else -> "All Tasks"
                    },
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.text
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    "Manage your daily activities",
                    fontSize = 12.sp,
                    color = p.secondaryText
                )
            }

            Button(
                onClick = onCreate,
                shape = RoundedCornerShape(9.dp)
            ) {
                Text("+ New Task")
            }
        }

        Spacer(Modifier.height(25.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            StatisticCard(
                "Total Tasks",
                total.toString(),
                "All your tasks",
                p.primary,
                Modifier.weight(1f)
            )

            StatisticCard(
                "Completed",
                completed.toString(),
                "Finished tasks",
                p.success,
                Modifier.weight(1f)
            )

            StatisticCard(
                "Remaining",
                remaining.toString(),
                "Tasks to do",
                p.high,
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(20.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = p.card,
            shape = RoundedCornerShape(12.dp),
            elevation = 1.dp
        ) {

            Column(
                Modifier.padding(18.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        "Your Progress",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = p.text,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        "${(progress * 100).toInt()}%",
                        color = p.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp),
                    color = p.primary,
                    backgroundColor = p.border
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "$completed of $total tasks completed",
                    fontSize = 11.sp,
                    color = p.secondaryText
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = search,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            placeholder = {
                Text(
                    "Search tasks...",
                    fontSize = 13.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = TextFieldDefaults.outlinedTextFieldColors(
                textColor = p.text,
                backgroundColor = p.input,
                cursorColor = p.primary,
                focusedBorderColor = p.primary,
                unfocusedBorderColor = p.border,
                placeholderColor = p.secondaryText
            )
        )

        Spacer(Modifier.height(18.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                "TASK LIST",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = p.secondaryText
            )

            Spacer(Modifier.width(8.dp))

            Text(
                visible.size.toString(),
                fontSize = 11.sp,
                color = p.secondaryText
            )
        }

        Spacer(Modifier.height(10.dp))

        error?.let {

            Text(
                it,
                color = p.high,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))
        }

        if (visible.isEmpty()) {

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        "✓",
                        fontSize = 38.sp,
                        color = p.secondaryText
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        if (search.isNotBlank()) {
                            "No matching tasks"
                        } else {
                            "No tasks yet"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.text
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Create a task to get started",
                        fontSize = 12.sp,
                        color = p.secondaryText
                    )
                }
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 15.dp)
            ) {

                items(
                    visible,
                    key = { it.id }
                ) { task ->

                    TodoItem(
                        task = task,
                        onToggle = {
                            onToggle(task, it)
                        },
                        onEdit = {
                            onEdit(task)
                        },
                        onDelete = {
                            onDelete(task)
                        }
                    )
                }
            }
        }
    }
}

// ============================================================
// 11. 统计卡片
// ============================================================

@Composable
private fun StatisticCard(
    title: String,
    value: String,
    description: String,
    accent: Color,
    modifier: Modifier = Modifier
) {

    val p = LocalTodoPalette.current

    Surface(
        modifier = modifier.height(112.dp),
        color = p.card,
        shape = RoundedCornerShape(12.dp),
        elevation = 2.dp
    ) {

        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    title,
                    fontSize = 12.sp,
                    color = p.secondaryText
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    value,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    color = p.text
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    description,
                    fontSize = 10.sp,
                    color = p.secondaryText
                )
            }

            Box(
                Modifier
                    .size(9.dp)
                    .background(
                        accent,
                        RoundedCornerShape(50)
                    )
            )
        }
    }
}

// ============================================================
// 12. 任务卡片
// ============================================================

@Composable
private fun TodoItem(
    task: Task,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val p = LocalTodoPalette.current

    val priorityColor = when (task.priority) {
        "High" -> p.high
        "Normal" -> p.normal
        else -> p.low
    }

    val priorityBackground = when (task.priority) {
        "High" -> p.highBg
        "Normal" -> p.normalBg
        else -> p.lowBg
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = p.card,
        shape = RoundedCornerShape(11.dp),
        elevation = 1.dp
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 15.dp,
                vertical = 13.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Checkbox(
                checked = task.done,
                onCheckedChange = onToggle,
                colors = CheckboxDefaults.colors(
                    checkedColor = p.success,
                    uncheckedColor = p.secondaryText
                )
            )

            Spacer(Modifier.width(8.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    task.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (task.done) {
                        p.secondaryText
                    } else {
                        p.text
                    },
                    textDecoration = if (task.done) {
                        TextDecoration.LineThrough
                    } else {
                        TextDecoration.None
                    }
                )

                Spacer(Modifier.height(7.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        task.category,
                        fontSize = 11.sp,
                        color = p.secondaryText
                    )

                    Spacer(Modifier.width(10.dp))

                    Box(
                        Modifier
                            .background(
                                priorityBackground,
                                RoundedCornerShape(5.dp)
                            )
                            .padding(
                                horizontal = 8.dp,
                                vertical = 3.dp
                            )
                    ) {

                        Text(
                            task.priority,
                            color = priorityColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (task.done) {

                        Spacer(Modifier.width(8.dp))

                        Text(
                            "Completed",
                            fontSize = 10.sp,
                            color = p.success
                        )
                    }
                }
            }

            TextButton(onClick = onEdit) {
                Text(
                    "Edit",
                    color = p.primary,
                    fontSize = 12.sp
                )
            }

            TextButton(onClick = onDelete) {
                Text(
                    "Delete",
                    color = p.high,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ============================================================
// 13. 任务编辑弹窗
// ============================================================

@Composable
private fun TaskEditorDialog(
    task: Task,
    onDismiss: () -> Unit,
    onSave: (Task) -> Unit
) {

    val p = LocalTodoPalette.current

    var title by remember {
        mutableStateOf(task.title)
    }

    var category by remember {
        mutableStateOf(task.category)
    }

    var priority by remember {
        mutableStateOf(task.priority)
    }

    AlertDialog(
        onDismissRequest = onDismiss,

        backgroundColor = p.card,

        title = {
            Text(
                if (task.title.isEmpty()) {
                    "Create Task"
                } else {
                    "Edit Task"
                },
                color = p.text,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                    },
                    label = {
                        Text("Task title")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.outlinedTextFieldColors(
                        textColor = p.text,
                        cursorColor = p.primary,
                        focusedBorderColor = p.primary,
                        unfocusedBorderColor = p.border
                    )
                )

                Choice(
                    label = "Category",
                    value = category,
                    options = categories,
                    onChange = {
                        category = it
                    }
                )

                Choice(
                    label = "Priority",
                    value = priority,
                    options = priorities,
                    onChange = {
                        priority = it
                    }
                )
            }
        },

        confirmButton = {

            Button(
                enabled = title.isNotBlank(),
                onClick = {

                    onSave(
                        task.copy(
                            title = title.trim(),
                            category = category,
                            priority = priority
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },

        dismissButton = {

            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// ============================================================
// 14. 下拉选择组件
// ============================================================

@Composable
private fun Choice(
    label: String,
    value: String,
    options: List<String>,
    onChange: (String) -> Unit
) {

    val p = LocalTodoPalette.current

    var expanded by remember {
        mutableStateOf(false)
    }

    Box {

        OutlinedButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {

            Text(
                "$label: $value",
                modifier = Modifier.weight(1f),
                color = p.text
            )

            Text(
                "⌄",
                color = p.secondaryText
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            }
        ) {

            options.forEach { option ->

                DropdownMenuItem(
                    onClick = {
                        onChange(option)
                        expanded = false
                    }
                ) {

                    Text(
                        option,
                        color = if (option == value) {
                            p.primary
                        } else {
                            p.text
                        }
                    )
                }
            }
        }
    }
}
