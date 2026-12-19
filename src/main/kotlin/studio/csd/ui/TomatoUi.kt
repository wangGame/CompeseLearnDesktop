//package studio.csd.ui
//
//import androidx.compose.foundation.background
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.material.Button
//import androidx.compose.material.ButtonDefaults
//import androidx.compose.material.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.modifier.modifierLocalConsumer
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.compose.ui.window.FrameWindowScope
//import studio.csd.constant.bgColor
//import studio.csd.constant.bottomColor
//import studio.csd.constant.bottomFontColor
//import studio.csd.constant.debugColor
//import studio.csd.constant.resetColor
//import studio.csd.constant.resetFontColor
//import studio.csd.constant.startColor
//import studio.csd.constant.startFontColor
//
//@Composable
//fun TomatoUi() {
//    Box(modifier = Modifier
//        .background(
//            color = debugColor)
//        .fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ){
//        Column (
//            horizontalAlignment = Alignment.CenterHorizontally,
//        ){
//            Text(text = "Pomodoro Timer!",
//                fontSize = 40.sp)
//            Text(text = "15:00")
//            Row (horizontalArrangement = Arrangement.spacedBy(10.dp)){
//                Button(
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = startColor,
//                        contentColor = startFontColor
//                    ),
//                    onClick = { /*TODO*/ }) {
//                    Text(text = "Start")
//                }
//                Button(
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = resetColor,
//                        contentColor = resetFontColor
//                    ),
//                    onClick = { /*TODO*/ }) {
//                    Text(text = "Reset")
//                }
//            }
//            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
//                Button(
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = bottomColor,
//                        contentColor = bottomFontColor
//                    ),
//                    onClick = { /*TODO*/ }
//                ) {
//                    Text(text = "15 minutes")
//                }
//                Button(
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = bottomColor,
//                        contentColor = bottomFontColor
//                    ),
//                    onClick = { /*TODO*/ }
//                ) {
//                    Text(text = "30 minutes")
//                }
//                Button(
//                    colors = ButtonDefaults.buttonColors(
//                        backgroundColor = bottomColor,
//                        contentColor = bottomFontColor
//                    ),
//                    onClick = { /*TODO*/ }
//                ) {
//                    Text(text = "60 minutes")
//                }
//            }
//        }
//    }
//}


package studio.csd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import studio.csd.modeview.TomatoModelView

private val PageBg = Color(0xFFF5F6FA)
private val CardBg = Color(0xFFFFFFFF)
private val Primary = Color(0xFFE85D5D)
private val PrimaryDark = Color(0xFFD94B4B)
private val TextMain = Color(0xFF30343B)
private val TextSecondary = Color(0xFF9299A5)
private val TimeBg = Color(0xFFFFF2F0)
private val OptionBg = Color(0xFFF0F2F6)

@Composable
fun TomatoUi() {
    val store = remember { ViewModelStore() }
    val tomatoModelView = remember(store) {
        ViewModelProvider.create(store)[TomatoModelView::class]
    }
    val uiStatez by tomatoModelView.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.width(420.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardBg,
            elevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 32.dp,
                    vertical = 36.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                // 标题
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Pomodoro Timer",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )

                    Text(
                        text = "专注当下，提高效率",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }

                // 计时器区域
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = TimeBg,
                    elevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "FOCUS TIME",
                            fontSize = 12.sp,
                            letterSpacing = 3.sp,
                            color = Primary,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = String.format(
                                "%02d:%02d",
                                uiStatez.remainingTime / 60,
                                uiStatez.remainingTime % 60
                            ),
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDark
                        )

                        Text(
                            text = "准备开始专注",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }

                // 开始和重置按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.elevation(
                            defaultElevation = 2.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = Primary,
                            contentColor = Color.White
                        ),
                        onClick = {
                            if (uiStatez.isRunning) {
                                tomatoModelView.pause()
                        } else {
                                tomatoModelView.start()
                        } }
                    ) {
                        Text(
                            text = "Start",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.elevation(
                            defaultElevation = 0.dp
                        ),
                        colors = ButtonDefaults.buttonColors(
                            backgroundColor = OptionBg,
                            contentColor = TextMain
                        ),
                        onClick = {
                            tomatoModelView.reset()
                        }
                    ) {
                        Text(
                            text = "Reset",
                            fontSize = 16.sp
                        )
                    }
                }

                // 时间选择
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "选择专注时长",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(15 to "15 min", 30 to "30 min", 60 to "60 min").forEach { (time, label) ->
                            Button(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp),
                                shape = RoundedCornerShape(10.dp),
                                elevation = ButtonDefaults.elevation(
                                    defaultElevation = 0.dp
                                ),
                                colors = ButtonDefaults.buttonColors(
                                    backgroundColor = OptionBg,
                                    contentColor = TextMain
                                ),
                                onClick = {
                                    tomatoModelView.selectTime(time)
                                }
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // 底部提示
                Text(
                    text = "专注  ·  坚持  ·  休息",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
