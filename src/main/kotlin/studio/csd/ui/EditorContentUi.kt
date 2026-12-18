package studio.csd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import studio.csd.ui.model.MainViewModel
import studio.csd.ui.theme.GuiShape
import studio.csd.ui.theme.Palette
import java.awt.Window

@Composable
fun EditorContent(modifier: Modifier, window: Window? = null) {
    val store = remember { ViewModelStore() }
    val mainViewModel = remember(store) {
        ViewModelProvider.create(store)[MainViewModel::class]
    }
    val editorMenus by mainViewModel.editorMenus.collectAsState()
    val editorMenusSub by mainViewModel.editorMenusSub.collectAsState()
    val openMenu by mainViewModel.openMenu.collectAsState()

    Surface(modifier) {
        Column {
            Row(
                modifier = Modifier
                    .background(Palette.menu)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                editorMenus.forEach { (title, items) ->
                    val expanded = openMenu == title
                    LabelBtn(
                        title,
                        color = if (expanded) Palette.muted else null,
                        onClick = { mainViewModel.setOpenMenu(title) }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { mainViewModel.setOpenMenu("") }
                    ) {
                        items.forEach { item ->
                            DropdownMenuItem(onClick = {
                                mainViewModel.setOpenMenu("")
                            }) {
                                Label(item, modifier = Modifier.padding(vertical = 0.dp))
                            }
                        }
                    }

                }
            }
            uiSpaceHori();
            Row(
                modifier = Modifier.background(Palette.menu)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                editorMenusSub.forEach { item ->
//                    Box(
//                        modifier = Modifier
//                            .background(Palette.menuSubBg,GuiShape.menuShape)
//                            .padding(horizontal = 10.dp)
//
//                    ){
//                        Label(
//                            item,
//                            color = Palette.muted
//                        )
//                    }

                    var hovered by remember { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (hovered) {
                                    Palette.active
                                } else {
                                    Palette.menuSubBg
                                },
                                shape = GuiShape.menuShape
                            ).border(
                                width = 1.dp,
                                color = if (hovered) {
                                    Palette.accent
                                } else {
                                    Color.White
                                },
                                shape = GuiShape.menuShape
                            )
                            .hoverable(
                                interactionSource = remember {
                                    MutableInteractionSource()
                                }
                            )
                            .padding(horizontal = 10.dp)
                    ) {
                        Label(
                            item,
                            color = Palette.muted
                        )
                    }
                }
            }
            EditorWorkspace(
                controls = {},
                resources = { ResourceBrowser(window) },
                canvas = { CanvasView() },
                nodes = {},
                output = {},
                properties = {}
            )
        }
    }
}
