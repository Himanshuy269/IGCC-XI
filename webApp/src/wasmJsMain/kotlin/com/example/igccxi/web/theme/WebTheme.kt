package com.example.igccxi.web.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ForestPrimary = Color(0xFF0E6245)
val ForestDark = Color(0xFF084832)
val ForestLight = Color(0xFFE6F5EE)
val ForestSurface = Color(0xFFD0EFE2)

val MintHero = Color(0xFFEBF7F1)
val LilacHero = Color(0xFFF4ECF8)

val SlateDark = Color(0xFF0F172A)
val SlateMuted = Color(0xFF64748B)
val SlateBorder = Color(0xFFE2E8F0)
val CardBackground = Color(0xFFFFFFFF)
val LiveGreen = Color(0xFF10B981)
val LiveGreenBg = Color(0xFFDCFCE7)
val LiveGreenText = Color(0xFF15803D)

private val LightColorScheme = lightColorScheme(
    primary = ForestPrimary,
    onPrimary = Color.White,
    primaryContainer = ForestLight,
    onPrimaryContainer = ForestDark,
    background = Color(0xFFF2F8F5),
    surface = CardBackground,
    onSurface = SlateDark,
    outline = SlateBorder
)

@Composable
fun IgccWebTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
