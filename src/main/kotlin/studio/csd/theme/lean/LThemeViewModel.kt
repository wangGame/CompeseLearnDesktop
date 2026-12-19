package studio.csd.theme.lean

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class LThemeViewModel : ViewModel() {
    private var _theme = MutableStateFlow<LThemeApp>(LThemeApp.Light)
    val theme = _theme.asStateFlow();

    private var _isDarkMode = MutableStateFlow<Boolean>(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    fun updateTheme(theme: LThemeApp) {
        _theme.value = theme
    }
}