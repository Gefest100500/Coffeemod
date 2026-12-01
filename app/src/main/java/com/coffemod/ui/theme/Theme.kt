package com.coffemod.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Палитра CoffeMod: персиково-бежевый фон, медь и пудра. */
object CoffeeColors {
    val Bg = Color(0xFFF7E9DA)
    val Card = Color(0xFFFFF8F0)
    val Panel = Color(0xFFF1DECB)
    val Text = Color(0xFF3B2A1E)
    val TextDim = Color(0xFF8A6F5C)
    val Accent = Color(0xFFB87333)
    val AccentDark = Color(0xFF8C5522)
    val Border = Color(0xFFE8CDB5)
    val Success = Color(0xFF6E8B3D)
    val Error = Color(0xFFC0392B)
}

private val WarmColors = lightColorScheme(
    primary = CoffeeColors.Accent,
    onPrimary = Color.White,
    primaryContainer = CoffeeColors.Border,
    onPrimaryContainer = Color(0xFF4A2E17),
    secondary = CoffeeColors.AccentDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E0CC),
    onSecondaryContainer = Color(0xFF3B2A1E),
    tertiary = CoffeeColors.Success,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE4EBD3),
    onTertiaryContainer = Color(0xFF2A3517),
    background = CoffeeColors.Bg,
    onBackground = CoffeeColors.Text,
    surface = CoffeeColors.Card,
    onSurface = CoffeeColors.Text,
    surfaceVariant = CoffeeColors.Panel,
    onSurfaceVariant = CoffeeColors.TextDim,
    outline = CoffeeColors.Border,
    error = CoffeeColors.Error,
    errorContainer = Color(0xFFF7DAD6),
    onErrorContainer = Color(0xFF4A120C),
)

@Composable
fun CoffeModTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = WarmColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
