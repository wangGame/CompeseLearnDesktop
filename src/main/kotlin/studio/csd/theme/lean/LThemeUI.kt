package studio.csd.theme.lean

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import studio.csd.ui.model.MainViewModel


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

    Column(modifier= Modifier.fillMaxSize().background(color = theme.themeColors.bg)) {

        Row(modifier = Modifier.fillMaxWidth().background(color = theme.themeColors.bg)) {
            Button(onClick = {lThemeApp.updateTheme(LThemeApp.Light)}){
                Text("Light")
            }
            Button(onClick = {lThemeApp.updateTheme(LThemeApp.Dark)}){
                Text("Dark")
            }
            Button(onClick = {lThemeApp.updateTheme(LThemeApp.Blue)}){
                Text("Blue")
            }
        }

        var checked by remember {
            mutableStateOf("")
        }

        var listOf = listOf<Pair<String, LThemeApp>>(
            "Light" to LThemeApp.Light,
            "Dark" to LThemeApp.Dark,
            "Blue" to LThemeApp.Blue
        )
//        for (app in listOf) {
//            Row(
//                Modifier.clickable(onClick = {
//                    checked = app.first
//                }).padding(16.dp),
//            ) {
//
//                Checkbox(
//                    checked = checked == app.first,
//                    onCheckedChange = {
//                        if (app.first == checked) {
//                            lThemeApp.updateTheme(app.second)
//                        }
//                    }
//                )
//                Text(app.first)
//            }
//        }
        for (app in listOf) {
            Row(
                Modifier
                    .clickable {
                        lThemeApp.updateTheme(app.second)
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = lThemeApp.theme.value == app.second,
                    onCheckedChange = {
                        if (it) {
                            lThemeApp.updateTheme(app.second)
                        }
                    }
                )

                Text(app.first)
            }
            println("当前主题：${lThemeApp.theme.value}")
            println("列表主题：${app.second}")
            println("是否相等：${lThemeApp.theme == app.second.themeColors}")
        }


    }
}