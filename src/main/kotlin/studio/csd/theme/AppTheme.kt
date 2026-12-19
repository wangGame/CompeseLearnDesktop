package studio.csd.theme

import androidx.compose.ui.graphics.Color

sealed class AppTheme(
    val colors: ThemeColors
) {

    data object Light : AppTheme(
        ThemeColors(
            background = Color(0xFFF5F5F5),
            surface = Color.White,
            primary = Color(0xFF2196F3),
            text = Color(0xFF212121),
            secondaryText = Color(0xFF757575),
            button = Color(0xFF2196F3)
        )
    )

    data object Dark : AppTheme(
        ThemeColors(
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            primary = Color(0xFF90CAF9),
            text = Color.White,
            secondaryText = Color(0xFFBDBDBD),
            button = Color(0xFF1565C0)
        )
    )

    data object Blue : AppTheme(
        ThemeColors(
            background = Color(0xFFE3F2FD),
            surface = Color.White,
            primary = Color(0xFF1565C0),
            text = Color(0xFF0D47A1),
            secondaryText = Color(0xFF5472A3),
            button = Color(0xFF1976D2)
        )
    )
}