package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = KeralaGreenDark,
    onPrimary = CleanDarkBackground,
    secondary = SpiceOrangeDark,
    onSecondary = CleanDarkBackground,
    tertiary = CoconutBrownDark,
    background = CleanDarkBackground,
    surface = CleanDarkSurface,
    onBackground = WarmGreyDark,
    onSurface = WarmGreyDark
)

private val LightColorScheme = lightColorScheme(
    primary = KeralaGreen,
    onPrimary = WarmAlabaster,
    secondary = SpiceOrange,
    onSecondary = WarmAlabaster,
    tertiary = CoconutBrown,
    background = WarmAlabaster,
    surface = androidx.compose.ui.graphics.Color.White,
    onBackground = RichCharcoal,
    onSurface = RichCharcoal
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep custom brand colors consistent by default to ensure cafe theme is preserved
    brandTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
