package studio.csd.ui.model

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CanvasViewModel : ViewModel(){
    private var _selectedResource = MutableStateFlow<String?>("")
    val selectedResource = _selectedResource.asStateFlow()
    fun selectResource(resourceName: String) {
        _selectedResource.value = resourceName
    }

}