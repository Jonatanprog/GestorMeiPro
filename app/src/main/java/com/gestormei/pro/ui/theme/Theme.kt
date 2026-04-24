package com.gestormei.pro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// =======================
// 🎨 CORES OFICIAIS DO APP
// =======================

// Base
val PrimaryDark = Color(0xFF0F1115)
val PrimaryDarker = Color(0xFF0A0C10)

// Accent principal (estilo Nubank premium)
val AccentPurple = Color(0xFF8A05BE)

// Cards
val CardDark = Color(0xFF1A1C22)

// Texto
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFB0B3C0)

// =======================
// 🧠 COLOR SCHEME
// =======================

private val DarkColorScheme = darkColorScheme(
    primary = AccentPurple,
    background = PrimaryDark,
    surface = CardDark,
    onPrimary = White,
    onBackground = White,
    onSurface = White
)

@Composable
fun SeuAppTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = DarkColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = Typography(),
        content = content
    )
}