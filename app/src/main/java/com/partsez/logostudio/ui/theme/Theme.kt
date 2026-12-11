package com.partsez.logostudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Kofe = Color(0xFFB45309)
val KofeDark = Color(0xFF2A1400)
val KofeMid = Color(0xFF5A2D00)
val Shaftoly = Color(0xFFF8C8A0)
val ShaftolyLight = Color(0xFFFCE8D8)

private val LightColors = lightColorScheme(
    primary = Kofe,
    onPrimary = Color.White,
    primaryContainer = ShaftolyLight,
    onPrimaryContainer = Color(0xFF4A2300),
    secondaryContainer = Shaftoly,
    onSecondaryContainer = Color(0xFF2A1400),
    background = Color.White,
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F1F1),
    outlineVariant = Color(0xFFD0D0D0)
)

@Composable
fun PartsezTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
