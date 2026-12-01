package com.coffemod.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Палитра CoffeMod: тёмный шоколад, оранжевый акцент, кремовый текст. */
object CoffeeColors {
    val Bg = Color(0xFF1F130D)
    val Card = Color(0xFF2A1A11)
    val Panel = Color(0xFF3A2618)
    val Text = Color(0xFFF7EFE4)
    val TextDim = Color(0xFFC7B29B)
    val Accent = Color(0xFFF28C28)
    val AccentDark = Color(0xFFC96A12)
    val Border = Color(0xFF7A4A22)
    val Success = Color(0xFF7BC96F)
    val Error = Color(0xFFFF6B6B)
}

private val DarkColors = darkColorScheme(
    primary = CoffeeColors.Accent,
    onPrimary = Color(0xFF231405),
    primaryContainer = CoffeeColors.AccentDark,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFB067),
    onSecondary = Color(0xFF2A1706),
    secondaryContainer = Color(0xFF3A2A16),
    onSecondaryContainer = Color(0xFFFFD9B0),
    tertiary = CoffeeColors.Success,
    onTertiary = Color(0xFF0B2313),
    tertiaryContainer = Color(0xFF1F3A1C),
    onTertiaryContainer = Color(0xFFB7EFAE),
    background = CoffeeColors.Bg,
    onBackground = CoffeeColors.Text,
    surface = CoffeeColors.Card,
    onSurface = CoffeeColors.Text,
    surfaceVariant = CoffeeColors.Panel,
    onSurfaceVariant = CoffeeColors.TextDim,
    outline = CoffeeColors.Border,
    error = CoffeeColors.Error,
    errorContainer = Color(0xFF3A1612),
    onErrorContainer = Color(0xFFFFC9C0),
)

private val LightColors = lightColorScheme(
    primary = CoffeeColors.AccentDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0C2),
    onPrimaryContainer = Color(0xFF3A1F05),
    secondary = Color(0xFF8A5A12),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE6C6),
    onSecondaryContainer = Color(0xFF2B1B03),
    tertiary = Color(0xFF15803D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC6EFCE),
    onTertiaryContainer = Color(0xFF052E16),
    background = Color(0xFFFBF5EC),
    onBackground = Color(0xFF1E1710),
    surface = Color(0xFFFFFCF7),
    onSurface = Color(0xFF1E1710),
    surfaceVariant = Color(0xFFF0E6D8),
    onSurfaceVariant = Color(0xFF5A4A3A),
    outline = Color(0xFFC9B8A3),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFADAD7),
    onErrorContainer = Color(0xFF410E0B),
)

@Composable
fun CoffeModTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
