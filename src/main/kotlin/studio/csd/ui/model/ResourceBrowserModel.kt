package studio.csd.ui.model

import androidx.lifecycle.ViewModel
import com.kw.gdx.event.simpleevent.EventManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal const val RESOURCE_SELECTED_EVENT = "RESOURCE_SELECTED_EVENT"

class ResourceBrowserModel : ViewModel() {
    val items: List<String> = List(110) { index -> "test $index" }

    private val _selectedIndex = MutableStateFlow<Int?>(null)
    val selectedIndex = _selectedIndex.asStateFlow()



    fun select(index: Int) {
        if (index !in items.indices) return

        _selectedIndex.value = index
        EventManager.getInstance().submit(RESOURCE_SELECTED_EVENT, items[index])
    }
}
