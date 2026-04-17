package com.example.biometricosapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta deportiva: negro, verde neón, gris
private val ColorScheme = darkColorScheme(
    primary          = Color(0xFF00E676),   // verde neón
    onPrimary        = Color(0xFF000000),
    secondary        = Color(0xFF69F0AE),
    onSecondary      = Color(0xFF000000),
    background       = Color(0xFF121212),
    onBackground     = Color(0xFFE0E0E0),
    surface          = Color(0xFF1E1E1E),
    onSurface        = Color(0xFFE0E0E0),
    surfaceVariant   = Color(0xFF2C2C2C),
    onSurfaceVariant = Color(0xFFBDBDBD),
    error            = Color(0xFFCF6679),
    onError          = Color(0xFF000000)
)

/**
 * ERROR ORIGINAL: estaba declarado como `annotation class BiometricosTheme(...)`,
 * lo cual causa un error de compilación porque MainActivity lo llama como función @Composable.
 * CORRECCIÓN: se convierte en función @Composable normal que envuelve MaterialTheme.
 */
@Composable
fun BiometricosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColorScheme,
        typography   = Typography,
        content      = content
    )
}