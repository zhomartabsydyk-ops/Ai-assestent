package com.atlas.assistant.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF05010F)
val SurfaceDark = Color(0xFF120A2B)
val Violet = Color(0xFF8B5CF6)
val VioletLight = Color(0xFFC4B5FD)
val TextMain = Color(0xFFF3EEFF)

@Composable
fun AtlasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            onPrimary = Color.White,
            secondary = VioletLight,
            background = Bg,
            onBackground = TextMain,
            surface = SurfaceDark,
            onSurface = TextMain,
        ),
        content = content
    )
}
