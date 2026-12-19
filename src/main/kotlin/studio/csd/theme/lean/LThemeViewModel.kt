package studio.csd.theme.lean

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

@Suppress("DEPRECATION")
class LThemeViewModel : ViewModel() {
    private var _theme = MutableStateFlow<LThemeApp>(LThemeApp.Light)
    private val _themeMap = MutableStateFlow<Map<String, LThemeApp>>(
        mapOf(
            "Light" to LThemeApp.Light,
            "Dark" to LThemeApp.Dark,
            "Blue" to LThemeApp.Blue
        )
    )
    private val _sliderValue = MutableStateFlow(0f)
    private val _text = MutableStateFlow("");
    private val _outLinetextFieldText = MutableStateFlow("")

    val theme = _theme.asStateFlow();
    val themeMap = _themeMap.asStateFlow()
    val text = _text.asStateFlow()
    val outLinetextFieldText = _outLinetextFieldText.asStateFlow()
    val sliderValue = _sliderValue.asStateFlow()

    fun updateTheme(theme: LThemeApp) {
        _theme.value = theme
    }

    fun updateText(newText: String) {
        _text.value = newText
    }

    fun updateOutLineText(newText: String) {
        _outLinetextFieldText.value = newText
    }

    fun updateSliderValue(newValue: Float) {
        _sliderValue.value = newValue
    }
}