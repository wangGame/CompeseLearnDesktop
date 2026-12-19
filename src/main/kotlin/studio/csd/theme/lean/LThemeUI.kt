package studio.csd.theme.lean

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Checkbox
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExposedDropdownMenuBox
import androidx.compose.material.IconButton
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.RadioButton
import androidx.compose.material.RangeSlider
import androidx.compose.material.Slider
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore


fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Theme UI",
        state = rememberWindowState(width = 1100.dp, height = 700.dp)
    ) {
        MyApp()
    }
}

@Composable
fun MyApp(){
//    var theme by remember {
//        mutableStateOf<LThemeApp>(LThemeApp.Light)
//    }
//    Row(modifier = Modifier.fillMaxSize().background(color = theme.themeColors.bg)) {
//        Button(onClick = {theme=LThemeApp.Light}){
//            Text("Light")
//        }
//        Button(onClick = {theme=LThemeApp.Dark}){
//            Text("Dark")
//        }
//        Button(onClick = {theme=LThemeApp.Blue}){
//            Text("Blue")
//        }
//    }

    var viewModelStore = remember {
        ViewModelStore()
    }
    val lThemeApp = remember(viewModelStore) {
        ViewModelProvider.create(viewModelStore)[LThemeViewModel::class]
    }
    val theme by lThemeApp.theme.collectAsState()
    val themeMap by lThemeApp.themeMap.collectAsState()
    val textFieldText by lThemeApp.text.collectAsState()
    val outLinetextFieldText by lThemeApp.outLinetextFieldText.collectAsState()
    Column(modifier= Modifier.fillMaxSize().background(color = theme.themeColors.bg)) {

//        LazyVerticalGrid(
//            columns = 10
//        )
//
//


        CircularProgressIndicator(
            progress = lThemeApp.sliderValue.collectAsState().value / 100f,
            modifier = Modifier.padding(16.dp)
        )

        LinearProgressIndicator(
            progress = lThemeApp.sliderValue.collectAsState().value / 100f,
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )

//        Card(
//            modifier = Modifier.size(500.dp,500.dp).padding(16.dp).background(color = theme.themeColors.bg),
//            elevation = 20.dp,
//
//        ) {
//            Text("Current Theme: ")
//        }

        TextButton(onClick = { lThemeApp.updateTheme(LThemeApp.Dark) }) {
            Text("Dark")
        }

        IconButton(
            onClick = { lThemeApp.updateTheme(LThemeApp.Blue) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Blue")
        }

       Button(onClick = { lThemeApp.updateTheme(LThemeApp.Light) }) {
            Text("Light")
        }


        sliderTest(lThemeApp)
        outlinedTextFieldTest(outLinetextFieldText, lThemeApp)
        textFieldTest(textFieldText, lThemeApp)
        buttonSelect(theme, lThemeApp)
        CheckBoxSelect(themeMap, lThemeApp)
        radioSelect(themeMap, lThemeApp)

    }
}


@Composable
private fun sliderTest(lThemeApp: LThemeViewModel) {
    Text("Slider Value: ${lThemeApp.sliderValue.collectAsState().value}")
    Slider(
        value = lThemeApp.sliderValue.collectAsState().value,
        onValueChange = { newValue ->
            lThemeApp.updateSliderValue(newValue)
            println("Slider value changed: $newValue")
        },
        modifier = Modifier.padding(16.dp),
        steps = 10,
        valueRange = 0f..100f

    )
}

@Composable
private fun outlinedTextFieldTest(outLinetextFieldText: String, lThemeApp: LThemeViewModel) {
    androidx.compose.material.OutlinedTextField(
        value = outLinetextFieldText,
        onValueChange = { newText ->
            lThemeApp.updateOutLineText(newText)
            println("Text changed: $newText")
        },
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun textFieldTest(text: String, lThemeApp: LThemeViewModel) {
    Text(
        text = "Current Text: $text",
        modifier = Modifier.padding(16.dp)
    )
    TextField(
        value = text,
        onValueChange = { newText ->
            lThemeApp.updateText(newText)
            println("Text changed: $newText")
        },
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun radioSelect(
    themeMap: Map<String, LThemeApp>,
    lThemeApp: LThemeViewModel
) {
    for (app in themeMap) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    lThemeApp.updateTheme(app.value)
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row {
                RadioButton(
                    selected = lThemeApp.theme.value == app.value,
                    onClick = {
                        lThemeApp.updateTheme(app.value)
                    }
                )
                Text(app.key)
            }
        }
    }
}

@Composable
private fun CheckBoxSelect(
    themeMap: Map<String, LThemeApp>,
    lThemeApp: LThemeViewModel
) {
    for (app in themeMap) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable {
                    lThemeApp.updateTheme(app.value)
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = lThemeApp.theme.value == app.value,
                onCheckedChange = {
                    if (it) {
                        lThemeApp.updateTheme(app.value)
                    }
                }
            )

            Text(app.key)
        }
    }
}

@Composable
private fun buttonSelect(theme: LThemeApp, lThemeApp: LThemeViewModel) {
    Row(modifier = Modifier.fillMaxWidth().background(color = theme.themeColors.bg)) {
        Button(onClick = { lThemeApp.updateTheme(LThemeApp.Light) }) {
            Text("Light")
        }
        Button(onClick = { lThemeApp.updateTheme(LThemeApp.Dark) }) {
            Text("Dark")
        }
        Button(onClick = { lThemeApp.updateTheme(LThemeApp.Blue) }) {
            Text("Blue")
        }
    }
}