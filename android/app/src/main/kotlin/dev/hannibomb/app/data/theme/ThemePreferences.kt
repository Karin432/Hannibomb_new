package dev.hannibomb.app.data.theme

import androidx.compose.ui.graphics.Color
import dev.hannibomb.app.data.DarkThemeMode
import dev.hannibomb.app.data.NavMode
import dev.hannibomb.app.data.NavType
import dev.hannibomb.app.data.ThemePrefs

data class PaletteItem(
    val id: String = "",
    val name: String = "",
    val seed: Int,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val neutral: Color,
)

val PALETTE_PRESETS =
    listOf(
        PaletteItem(
            id = "purple",
            name = "Hannibomb Violet",
            seed = 0xFF6750A4.toInt(),
            primary = Color(0xFF6750A4),
            secondary = Color(0xFF9A82DB),
            tertiary = Color(0xFFEADDFF),
            neutral = Color(0xFFF7F2FA),
        ),
        PaletteItem(
            id = "blue",
            name = "Ocean",
            seed = 0xFF1976D2.toInt(),
            primary = Color(0xFF1976D2),
            secondary = Color(0xFF64B5F6),
            tertiary = Color(0xFFBBDEFB),
            neutral = Color(0xFFE3F2FD),
        ),
        PaletteItem(
            id = "orange",
            name = "Sunset",
            seed = 0xFFE64A19.toInt(),
            primary = Color(0xFFE64A19),
            secondary = Color(0xFFFF8A65),
            tertiary = Color(0xFFFFCCBC),
            neutral = Color(0xFFFBE9E7),
        ),
        PaletteItem(
            id = "rose",
            name = "Sakura",
            seed = 0xFFC2185B.toInt(),
            primary = Color(0xFFC2185B),
            secondary = Color(0xFFF06292),
            tertiary = Color(0xFFF8BBD0),
            neutral = Color(0xFFFCE4EC),
        ),
        PaletteItem(
            id = "amber",
            name = "Amber",
            seed = 0xFFF57C00.toInt(),
            primary = Color(0xFFF57C00),
            secondary = Color(0xFFFFB74D),
            tertiary = Color(0xFFFFE0B2),
            neutral = Color(0xFFFFF3E0),
        ),
        PaletteItem(
            id = "slate",
            name = "Slate",
            seed = 0xFF455A64.toInt(),
            primary = Color(0xFF455A64),
            secondary = Color(0xFF90A4AE),
            tertiary = Color(0xFFCFD8DC),
            neutral = Color(0xFFECEFF1),
        ),
    )

val PALETTE_ITEMS = PALETTE_PRESETS
