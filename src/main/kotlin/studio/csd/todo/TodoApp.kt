package studio.csd.todo

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.util.Base64
import java.util.UUID

private data class Task(val id: String, val title: String, val category: String, val priority: String, val done: Boolean = false)
private val categories = listOf("Work", "Personal", "Study")
private val priorities = listOf("High", "Normal", "Low")
private val store = Path.of(System.getProperty("user.home"), ".compose-todo", "tasks.tsv")
private fun encode(s: String) = Base64.getEncoder().encodeToString(s.toByteArray(Charsets.UTF_8))
private fun decode(s: String) = String(Base64.getDecoder().decode(s), Charsets.UTF_8)
private fun load(): List<Task> = if (!Files.exists(store)) emptyList() else Files.readAllLines(store).map { line ->
    val p = line.split('\t')
    Task(p[0], decode(p[1]), decode(p[2]), p[3], p[4].toBooleanStrict())
}
private fun save(tasks: List<Task>) {
    Files.createDirectories(store.parent)
    val temp = Files.createTempFile(store.parent, "tasks", ".tmp")
    try {
        Files.write(temp, tasks.map { listOf(it.id, encode(it.title), encode(it.category), it.priority, it.done.toString()).joinToString("\t") })
        Files.move(temp, store, StandardCopyOption.REPLACE_EXISTING)
    } finally { Files.deleteIfExists(temp) }
}

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Desktop TODO") {
        MaterialTheme { TodoApp() }
    }
}

@Composable
private fun TodoApp() {
    val loaded = remember { runCatching { load() } }
    var tasks by remember { mutableStateOf(loaded.getOrDefault(emptyList())) }
    var error by remember { mutableStateOf(loaded.exceptionOrNull()?.message) }
    var filter by remember { mutableStateOf("All") }
    var categoryFilter by remember { mutableStateOf("All categories") }
    var search by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Task?>(null) }
    var deleting by remember { mutableStateOf<Task?>(null) }
    fun update(next: List<Task>) {
        if (loaded.isFailure) { error = "Unable to read existing data. Restart after repairing the file."; return }
        runCatching { save(next) }.onSuccess { tasks = next; error = null }.onFailure { error = it.message }
    }
    val visible = tasks.filter {
        (filter == "All" || (filter == "Completed") == it.done) &&
        (categoryFilter == "All categories" || it.category == categoryFilter) &&
        it.title.contains(search, ignoreCase = true)
    }.sortedWith(compareBy<Task> { it.done }.thenBy { priorities.indexOf(it.priority) })
    Row(Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colors.surface, elevation = 4.dp, modifier = Modifier.width(210.dp).fillMaxHeight()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("TODO", style = MaterialTheme.typography.h4)
                Text("My workspace", style = MaterialTheme.typography.subtitle2)
                Divider()
                listOf("All", "Active", "Completed").forEach { item ->
                    TextButton(onClick = { filter = item }, modifier = Modifier.fillMaxWidth()) {
                        Text((if (filter == item) "• " else "") + item + " (" + tasks.count { item == "All" || (item == "Completed") == it.done } + ")")
                    }
                }
                Divider()
                Text("Categories")
                (listOf("All categories") + categories).forEach { item ->
                    TextButton(onClick = { categoryFilter = item }, modifier = Modifier.fillMaxWidth()) {
                        Text((if (categoryFilter == item) "• " else "") + item)
                    }
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(filter + " tasks", style = MaterialTheme.typography.h5, modifier = Modifier.weight(1f))
                Button(onClick = { editing = Task(UUID.randomUUID().toString(), "", categories.first(), "Normal") }) { Text("+ New task") }
            }
            Text("${tasks.count { it.done }} / ${tasks.size} completed")
            LinearProgressIndicator(progress = if (tasks.isEmpty()) 0f else tasks.count { it.done }.toFloat() / tasks.size, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(search, { search = it }, label = { Text("Search tasks") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colors.error) }
            if (visible.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text("No tasks") }
            else LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visible, key = { it.id }) { task ->
                    Card(elevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(task.done, { done -> update(tasks.map { if (it.id == task.id) it.copy(done = done) else it }) })
                            Column(Modifier.weight(1f)) {
                                Text(task.title, textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None)
                                Text("${task.category} · ${task.priority}", style = MaterialTheme.typography.caption)
                            }
                            TextButton(onClick = { editing = task }) { Text("Edit") }
                            TextButton(onClick = { deleting = task }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }
    editing?.let { task ->
        key(task.id) {
            var title by remember { mutableStateOf(task.title) }
            var category by remember { mutableStateOf(task.category) }
            var priority by remember { mutableStateOf(task.priority) }
            AlertDialog(onDismissRequest = { editing = null }, title = { Text("Task") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                        Choice("Category", category, categories) { category = it }
                        Choice("Priority", priority, priorities) { priority = it }
                    }
                },
                confirmButton = { Button(enabled = title.isNotBlank(), onClick = {
                    val next = task.copy(title = title.trim(), category = category, priority = priority)
                    update(if (tasks.any { it.id == task.id }) tasks.map { if (it.id == task.id) next else it } else tasks + next)
                    if (error == null) editing = null
                }) { Text("Save") } },
                dismissButton = { TextButton(onClick = { editing = null }) { Text("Cancel") } })
        }
    }
    deleting?.let { task ->
        AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Delete task?") }, text = { Text(task.title) },
            confirmButton = { TextButton(onClick = { update(tasks.filterNot { it.id == task.id }); deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } })
    }
}

@Composable
private fun Choice(label: String, value: String, options: List<String>, onChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("$label: $value") }
        DropdownMenu(expanded, { expanded = false }) {
            options.forEach { option -> DropdownMenuItem(onClick = { onChange(option); expanded = false }) { Text(option) } }
        }
    }
}
