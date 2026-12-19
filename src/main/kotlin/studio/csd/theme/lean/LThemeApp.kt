package studio.csd.theme.lean

import androidx.compose.ui.graphics.Color

sealed class LThemeApp(val themeColors: LThemeColors) {
    data object Light : LThemeApp(
        LThemeColors(
            bg = Color(0xFFF5F5F5)
        )
    )

    data object Dark : LThemeApp(
        LThemeColors(
            bg = Color(0xFF5F5959)
        )
    )

    data object Blue : LThemeApp(
        LThemeColors(
            bg = Color(0xFFE3F2FD)
        )
    )

}