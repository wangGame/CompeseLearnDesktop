package studio.csd.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.kw.gdx.event.simpleevent.EventListener
import com.kw.gdx.event.simpleevent.EventManager
import studio.csd.ui.model.CanvasViewModel
import studio.csd.ui.model.RESOURCE_SELECTED_EVENT
import studio.csd.ui.model.ResourceBrowserModel

@Composable
fun CanvasView() {
    val store = remember { ViewModelStore() }
    val canvasViewModel = remember(store) {
        ViewModelProvider.create(store)[CanvasViewModel::class]
    }
    val selectedResource by canvasViewModel.selectedResource.collectAsState()
    DisposableEffect(store) {
        onDispose { store.clear() }
    }

    DisposableEffect(Unit) {
        val events = EventManager.getInstance()
        val listener = object : EventListener<String>() {
            override fun listener(resourceName: String) {
                canvasViewModel.selectResource(resourceName)
            }
        }
        events.addEventListener(RESOURCE_SELECTED_EVENT, listener)
        onDispose {
            events.removeEventListener(RESOURCE_SELECTED_EVENT, listener)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(selectedResource ?: "请选择资源")
    }
}
