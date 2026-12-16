package studio.csd.ui

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import studio.csd.ui.model.ResourceBrowserModel
import studio.csd.ui.theme.Palette
import java.awt.Window

@Composable
internal fun ResourceBrowser(window: Window?) {
    val store = remember { ViewModelStore() }
    val model = remember(store) {
        ViewModelProvider.create(store)[ResourceBrowserModel::class]
    }
    DisposableEffect(store) {
        onDispose { store.clear() }
    }

    val selectedIndex by model.selectedIndex.collectAsState()
    val scrollState = rememberLazyListState()
    LazyColumn(
        state = scrollState,
        modifier = Modifier
            .fillMaxSize()
            .draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    scrollState.dispatchRawDelta(-delta)
                }
            )
    ) {
        itemsIndexed(model.items) { index, label ->
            LabelBtn(
                text = label,
                color = if (index == selectedIndex) Palette.active else null,
                onClick = { model.select(index) }
            )
        }
    }
}
