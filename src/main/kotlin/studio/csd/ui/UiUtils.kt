package studio.csd.ui

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.csd.ui.theme.GuiShape
import studio.csd.ui.theme.Palette

@Composable
fun EditorMenu(
    title:String,
    ){
    Box{

    }
}

@Composable
fun LabelBtn(
    text: String,
    color: Color? = null,
    shape: Shape = GuiShape.menuShape,
    pad: Int = 2,
    onClick: () -> Unit = {}
) {
    val background = if (color != null) Modifier.background(color, shape) else Modifier
    Row(
        background
            .padding( horizontal = 6.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Label(text,size = 12)
    }
}

@Composable
fun Label(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Palette.text,
    size: Int = 12,
    bold: Boolean = false,
    mono: Boolean = false
){
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        fontFamily = if (mono) FontFamily.Serif else FontFamily.SansSerif,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Preview
@Composable
fun testEditorMenu(){
    LabelBtn("test")
}

@Composable
fun uiSpaceHori(height: Int = 2,color: Color = Palette.line) {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(color)
    )
}