package studio.csd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class CounterViewModel : ViewModel() {
    private val _count = MutableStateFlow(0)
    val count = _count.asStateFlow()

    fun increment() {
        _count.update { it + 1 }
    }
}

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "ViewModel 计数器",
        state = rememberWindowState(width = 320.dp, height = 200.dp)
    ) {
        val store = remember { ViewModelStore() }
        val viewModel = remember(store) {
            ViewModelProvider.create(store)[CounterViewModel::class]
        }
        DisposableEffect(store) {
            onDispose { store.clear() }
        }

        val count by viewModel.count.collectAsState()
        MaterialTheme {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
            ) {
                Text("计数 $count")
                Button(onClick = viewModel::increment) {
                    Text("+1")
                }
            }
        }
    }
}
