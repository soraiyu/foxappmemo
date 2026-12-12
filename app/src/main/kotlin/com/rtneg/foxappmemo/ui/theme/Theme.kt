package com.rtneg.foxappmemo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    // Brand orange #F6882D; text on it is dark brown because white only
    // reaches 2.48:1 (see Color.kt).
    primary = FoxOrange,
    onPrimary = FoxBrownDark,
    primaryContainer = FoxOrangeContainer,
    onPrimaryContainer = FoxOrangeDark,
    secondary = FoxAmber,
    onSecondary = FoxBrownDark,
    secondaryContainer = FoxAmberLight,
    onSecondaryContainer = FoxAmberDark,
    tertiary = FoxBrown,
    onTertiary = FoxCream,
    tertiaryContainer = FoxOrangeContainer,
    onTertiaryContainer = FoxBrownDark,
    background = FoxCream,
    onBackground = FoxInk,
    surface = FoxCream,
    onSurface = FoxInk,
    onSurfaceVariant = FoxInkVariant,
)

private val DarkColorScheme = darkColorScheme(
    primary = FoxOrangeLight,
    onPrimary = FoxBrownDark,
    primaryContainer = FoxOrangeDark,
    onPrimaryContainer = FoxOrangeContainer,
    secondary = FoxAmberLight,
    onSecondary = FoxBrownDark,
    secondaryContainer = FoxAmberDark,
    onSecondaryContainer = FoxAmberLight,
    tertiary = FoxBrownLight,
    onTertiary = FoxBrownDark,
    tertiaryContainer = FoxBrown,
    onTertiaryContainer = FoxCream,
    background = FoxNightBackground,
    onBackground = FoxNightOnSurface,
    surface = FoxNightSurface,
    onSurface = FoxNightOnSurface,
    onSurfaceVariant = FoxBrownLight,
)

@Composable
fun FoxAppMemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // The fox palette is the shared identity with KyuubiMask, so it is the
    // default; dynamic (Material You) colours remain available opt-in.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
