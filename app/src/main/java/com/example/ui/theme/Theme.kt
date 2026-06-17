package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = BlueDeep,
    secondary = PurpleGrey80,
    tertiary = TechGold,
    background = DarkBackground,
    surface = SurfaceCardDark,
    onBackground = LightSurfaceBack,
    onSurface = LightSurfaceBack,
)

private val LightColorScheme = lightColorScheme(
    primary = BlueDeep,
    onPrimary = LightSurfaceCard,
    secondary = PurpleGrey40,
    tertiary = TechGold,
    background = LightSurfaceBack,
    surface = LightSurfaceCard,
    onBackground = BlueDeep,
    onSurface = BlueDeep,
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color support
    dynamicColor: Boolean = false, // Set to false to enforce our branded custom color pairs!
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
        content = content
    )
}
