package studio.csd.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import studio.csd.ui.theme.Palette
import java.awt.Window
import java.io.IOException
import java.nio.file.DirectoryIteratorException
import java.nio.file.Files
import java.nio.file.LinkOption.NOFOLLOW_LINKS
import java.nio.file.Path
import javax.swing.JFileChooser

@Composable
internal fun ResourceBrowser(window: Window?) {
    var root by remember { mutableStateOf<Path?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = { chooseResourceDirectory(window, root)?.let { root = it } }) {
                Label("选择目录", color = Palette.accentInk)
            }
            root?.let { Label(it.toString(), Modifier.weight(1f).padding(start = 8.dp), color = Palette.muted) }
        }

        root?.let { path -> key(path) { ResourceTree(path) } }
    }
}

private fun chooseResourceDirectory(window: Window?, current: Path?): Path? {
    val chooser = JFileChooser(current?.toFile()).apply {
        dialogTitle = "选择资源目录"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    }
    return if (chooser.showOpenDialog(window) == JFileChooser.APPROVE_OPTION) {
        chooser.selectedFile.toPath().toAbsolutePath().normalize()
    } else {
        null
    }
}

private data class ResourceEntry(val path: Path, val directory: Boolean)
private data class ResourceRow(val entry: ResourceEntry, val depth: Int)

private sealed interface DirectoryListing {
    data class Loaded(val entries: List<ResourceEntry>) : DirectoryListing
    data class Failed(val message: String) : DirectoryListing
}

@Composable
private fun ResourceTree(root: Path) {
    var expanded by remember(root) { mutableStateOf(setOf(root)) }
    var listings by remember(root) { mutableStateOf(emptyMap<Path, DirectoryListing>()) }
    val rows = remember(root, expanded, listings) {
        buildList {
            fun visit(entry: ResourceEntry, depth: Int) {
                add(ResourceRow(entry, depth))
                if (entry.path in expanded) {
                    val children = (listings[entry.path] as? DirectoryListing.Loaded)?.entries.orEmpty()
                    children.forEach { visit(it, depth + 1) }
                }
            }
            visit(ResourceEntry(root, directory = true), 0)
        }
    }

    LazyColumn(Modifier.fillMaxSize()) {
        items(rows, key = { it.entry.path.toString() }) { (entry, depth) ->
            val open = entry.path in expanded
            val listing = listings[entry.path]
            if (open && listing == null) {
                LaunchedEffect(entry.path) {
                    val result = withContext(Dispatchers.IO) { readDirectory(entry.path) }
                    listings = listings + (entry.path to result)
                }
            }
            val indent = (8 + depth.coerceAtMost(16) * 14).dp
            val prefix = when {
                open -> "▾ "
                entry.directory -> "▸ "
                else -> "    "
            }
            val row = Modifier.fillMaxWidth()
            val interaction = if (entry.directory) {
                row.clickable {
                    expanded = if (open) expanded - entry.path else expanded + entry.path
                    if (listing is DirectoryListing.Failed) listings = listings - entry.path
                }
            } else {
                row
            }
            Label(prefix + (entry.path.fileName?.toString() ?: entry.path.toString()),
                interaction.padding(start = indent, end = 8.dp, top = 4.dp, bottom = 4.dp))

            if (open) {
                val status = when (listing) {
                    null -> "正在读取…"
                    is DirectoryListing.Failed -> listing.message
                    is DirectoryListing.Loaded -> if (listing.entries.isEmpty()) "空目录" else null
                }
                status?.let { Label(it, Modifier.padding(start = indent + 14.dp), color = Palette.muted) }
            }
        }
    }
}

private fun readDirectory(path: Path): DirectoryListing {
    return try {
        val entries = Files.newDirectoryStream(path).use { stream ->
            stream.map { ResourceEntry(it, Files.isDirectory(it, NOFOLLOW_LINKS)) }
                .sortedWith(compareByDescending<ResourceEntry> { it.directory }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.path.fileName.toString() })
        }
        DirectoryListing.Loaded(entries)
    } catch (error: IOException) {
        DirectoryListing.Failed("无法读取目录")
    } catch (error: DirectoryIteratorException) {
        DirectoryListing.Failed("无法读取目录")
    } catch (error: SecurityException) {
        DirectoryListing.Failed("没有权限读取目录")
    }
}
